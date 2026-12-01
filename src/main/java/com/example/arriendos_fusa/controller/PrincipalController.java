package com.example.arriendos_fusa.controller;

import com.example.arriendos_fusa.dao.ClienteDAOImpl;
import com.example.arriendos_fusa.dao.InstrumentoDAOImpl;
import com.example.arriendos_fusa.model.Cliente;
import com.example.arriendos_fusa.model.Instrumento;
import com.example.arriendos_fusa.repository.ArriendoRepository;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.collections.transformation.FilteredList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;

public class PrincipalController {

    private static final String FXML_FORM_INSTRUMENTO = "/com/example/arriendos_fusa/instrumento-form.fxml";
    private static final String FXML_ARRIENDO = "/com/example/arriendos_fusa/arriendo-view.fxml";

    @FXML private TextField txtBuscar;
    @FXML private Button btnNuevo;
    @FXML private Button btnArreandar; // Coincide con el fx:id actual en tu FXML
    @FXML private Button btnEditar;
    @FXML private Button btnEliminar;

    @FXML private TableView<Instrumento> tablaInstrumentos;
    @FXML private TableColumn<Instrumento, String> colCodigo;
    @FXML private TableColumn<Instrumento, String> colTipo;
    @FXML private TableColumn<Instrumento, String> colMarcaModelo;
    @FXML private TableColumn<Instrumento, String> colEstado;
    @FXML private TableColumn<Instrumento, String> colCliente;
    @FXML private TableColumn<Instrumento, String> colTarifa;

    @FXML private Label lblEstado;
    @FXML private Label lblTotalInstrumentos;
    @FXML private Label lblSumaTarifas;

    private final ArriendoRepository repository =
            new ArriendoRepository(new ClienteDAOImpl(), new InstrumentoDAOImpl());
    private final ObservableList<Instrumento> listaMaestra = FXCollections.observableArrayList();
    private FilteredList<Instrumento> listaFiltrada;
    private final Map<String, Integer> arriendosPorCliente = new HashMap<>();
    private final NumberFormat formatoMoneda = NumberFormat.getCurrencyInstance(new Locale("es", "CL"));

    @FXML
    public void initialize() {
        formatoMoneda.setMaximumFractionDigits(0);
        configurarColumnas();
        configurarFiltro();
        cargarDatos();
    }

    private void configurarColumnas() {
        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getCodigo()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getTipo()));
        colMarcaModelo.setCellValueFactory(c ->
                new SimpleStringProperty(c.getValue().getMarca() + " " + c.getValue().getModelo()));
        colEstado.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getEstado()));
        colCliente.setCellValueFactory(c -> {
            Cliente cli = c.getValue().getCliente();
            String texto = (cli == null) ? "-" : cli.getNombreCompleto() + " (" + cli.getRut() + ")";
            return new SimpleStringProperty(texto);
        });
        colTarifa.setCellValueFactory(c -> {
            double tarifa = calcularTarifaConCache(c.getValue());
            return new SimpleStringProperty(formatoMoneda.format(tarifa));
        });
    }

    private void configurarFiltro() {
        listaFiltrada = new FilteredList<>(listaMaestra, p -> true);
        tablaInstrumentos.setItems(listaFiltrada);

        txtBuscar.textProperty().addListener((obs, oldVal, newVal) -> {
            String filtro = (newVal == null) ? "" : newVal.trim().toLowerCase();
            listaFiltrada.setPredicate(inst -> {
                if (filtro.isEmpty()) {
                    return true;
                }
                if (inst.getCodigo().toLowerCase().contains(filtro)
                        || inst.getTipo().toLowerCase().contains(filtro)
                        || inst.getMarca().toLowerCase().contains(filtro)
                        || inst.getModelo().toLowerCase().contains(filtro)
                        || inst.getEstado().toLowerCase().contains(filtro)) {
                    return true;
                }
                Cliente cli = inst.getCliente();
                return cli != null && (cli.getRut().toLowerCase().contains(filtro)
                        || cli.getNombreCompleto().toLowerCase().contains(filtro));
            });
            actualizarResumen();
        });
    }

    public void cargarDatos() {
        try {
            List<Instrumento> instrumentos = repository.listarInstrumentos();
            arriendosPorCliente.clear();
            for (Instrumento inst : instrumentos) {
                if (Instrumento.ESTADO_ARRENDADO.equals(inst.getEstado()) && inst.getCliente() != null) {
                    arriendosPorCliente.merge(inst.getCliente().getRut(), 1, Integer::sum);
                }
            }
            listaMaestra.setAll(instrumentos);
            tablaInstrumentos.refresh();
            actualizarResumen();
        } catch (SQLException e) {
            mostrarMensaje("Error al cargar instrumentos: " + e.getMessage(), true);
        }
    }

    private double calcularTarifaConCache(Instrumento inst) {
        if (inst.getCliente() == null) {
            return inst.calcularTarifaDiaria(false);
        }
        int cantidad = arriendosPorCliente.getOrDefault(inst.getCliente().getRut(), 0);
        return inst.calcularTarifaDiaria(cantidad >= 3);
    }

    private void actualizarResumen() {
        int total = listaFiltrada.size();
        double suma = 0;
        for (Instrumento inst : listaFiltrada) {
            suma += calcularTarifaConCache(inst);
        }
        lblTotalInstrumentos.setText("Total instrumentos: " + total);
        lblSumaTarifas.setText("Suma total tarifas diarias: " + formatoMoneda.format(suma));
    }

    @FXML
    private void nuevoInstrumento() {
        abrirFormularioInstrumento(null);
    }

    @FXML
    private void editarInstrumento() {
        Instrumento seleccionado = tablaInstrumentos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarMensaje("Seleccione un instrumento de la tabla para editar.", true);
            return;
        }
        abrirFormularioInstrumento(seleccionado);
    }

    @FXML
    private void arrendarInstrumento() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(FXML_ARRIENDO));
            Parent root = loader.load();

            ArriendoController controller = loader.getController();
            controller.setRepository(repository);

            Stage stage = crearModal("Nuevo Arriendo de Instrumentos", root);
            stage.showAndWait();

            if (controller.isConfirmado()) {
                cargarDatos();
                mostrarMensaje("Arriendo registrado correctamente.", false);
            }
        } catch (IOException e) {
            mostrarMensaje("No se pudo abrir la ventana de arriendo: " + e.getMessage(), true);
        }
    }

    @FXML
    private void eliminarInstrumento() {
        Instrumento seleccionado = tablaInstrumentos.getSelectionModel().getSelectedItem();
        if (seleccionado == null) {
            mostrarMensaje("Seleccione un instrumento de la tabla para eliminar.", true);
            return;
        }

        Alert confirm = new Alert(Alert.AlertType.CONFIRMATION);
        confirm.setTitle("Confirmar eliminación");
        confirm.setHeaderText("Eliminar instrumento " + seleccionado.getCodigo());
        confirm.setContentText("¿Está seguro de eliminar " + seleccionado.getMarca() + " " + seleccionado.getModelo() + "?");

        Optional<ButtonType> respuesta = confirm.showAndWait();
        if (respuesta.isPresent() && respuesta.get() == ButtonType.OK) {
            try {
                if (repository.eliminarInstrumento(seleccionado.getCodigo())) {
                    cargarDatos();
                    mostrarMensaje("Instrumento " + seleccionado.getCodigo() + " eliminado.", false);
                }
            } catch (IllegalStateException | SQLException e) {
                mostrarMensaje(e.getMessage(), true);
            }
        }
    }

    private void abrirFormularioInstrumento(Instrumento instrumentoAEditar) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(FXML_FORM_INSTRUMENTO));
            Parent root = loader.load();

            InstrumentoFormController controller = loader.getController();
            controller.inicializar(repository, instrumentoAEditar);

            String titulo = (instrumentoAEditar == null) ? "Registrar Instrumento" : "Editar Instrumento";
            Stage stage = crearModal(titulo, root);
            stage.showAndWait();

            if (controller.isGuardado()) {
                cargarDatos();
                mostrarMensaje(instrumentoAEditar == null
                        ? "Instrumento registrado correctamente."
                        : "Instrumento actualizado correctamente.", false);
            }
        } catch (IOException e) {
            mostrarMensaje("No se pudo abrir el formulario de instrumento: " + e.getMessage(), true);
        }
    }

    private Stage crearModal(String titulo, Parent root) {
        Stage stage = new Stage();
        stage.setTitle(titulo);
        stage.initModality(Modality.WINDOW_MODAL);
        stage.initOwner(tablaInstrumentos.getScene().getWindow());
        stage.setScene(new Scene(root));
        stage.setResizable(false);
        return stage;
    }

    private void mostrarMensaje(String mensaje, boolean esError) {
        lblEstado.setText(mensaje);
        lblEstado.setStyle(esError ? "-fx-text-fill: #DC2626;" : "-fx-text-fill: #16A34A;");
    }
}