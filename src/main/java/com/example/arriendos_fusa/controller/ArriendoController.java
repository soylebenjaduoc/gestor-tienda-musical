package com.example.arriendos_fusa.controller;

import com.example.arriendos_fusa.model.Cliente;
import com.example.arriendos_fusa.model.Instrumento;
import com.example.arriendos_fusa.repository.ArriendoRepository;
import javafx.beans.property.BooleanProperty;
import javafx.beans.property.SimpleBooleanProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.CheckBoxTableCell;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.util.StringConverter;

import java.io.IOException;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class ArriendoController {

    private static final String FXML_NUEVO_CLIENTE = "/com/example/arriendos_fusa/cliente-form.fxml";
    private static final int MINIMO_DESCUENTO = 3;

    @FXML private ComboBox<Cliente> cbCliente;
    @FXML private Button btnNuevoCliente;
    @FXML private Label lblArrendadosPrevios;

    @FXML private TableView<ItemStock> tablaStock;
    @FXML private TableColumn<ItemStock, Boolean> colSeleccionar;
    @FXML private TableColumn<ItemStock, String> colCodigo;
    @FXML private TableColumn<ItemStock, String> colTipo;
    @FXML private TableColumn<ItemStock, String> colMarcaModelo;
    @FXML private TableColumn<ItemStock, String> colTarifa;

    @FXML private Label lblDescuento;
    @FXML private Label lblSeleccionados;
    @FXML private Label lblTotalDiario;
    @FXML private Button btnCancelar;
    @FXML private Button btnConfirmar;

    private ArriendoRepository repository;
    private final ObservableList<ItemStock> stockDisponible = FXCollections.observableArrayList();
    private final NumberFormat formatoMoneda = NumberFormat.getCurrencyInstance(new Locale("es", "CL"));
    private int arriendosPreviosCliente = 0;
    private boolean confirmado = false;

    @FXML
    public void initialize() {
        formatoMoneda.setMaximumFractionDigits(0);

        cbCliente.setConverter(new StringConverter<>() {
            @Override
            public String toString(Cliente c) {
                return (c == null) ? "" : c.getRut() + " - " + c.getNombreCompleto();
            }

            @Override
            public Cliente fromString(String s) {
                return null;
            }
        });

        tablaStock.setEditable(true);
        colSeleccionar.setEditable(true);
        colSeleccionar.setCellValueFactory(c -> c.getValue().seleccionadoProperty());
        colSeleccionar.setCellFactory(CheckBoxTableCell.forTableColumn(colSeleccionar));

        colCodigo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getInstrumento().getCodigo()));
        colTipo.setCellValueFactory(c -> new SimpleStringProperty(c.getValue().getInstrumento().getTipo()));
        colMarcaModelo.setCellValueFactory(c -> new SimpleStringProperty(
                c.getValue().getInstrumento().getMarca() + " " + c.getValue().getInstrumento().getModelo()));
        colTarifa.setCellValueFactory(c -> new SimpleStringProperty(
                formatoMoneda.format(c.getValue().getInstrumento().calcularTarifaDiaria())));

        tablaStock.setItems(stockDisponible);
    }

    public void setRepository(ArriendoRepository repository) {
        this.repository = repository;
        cargarClientes(null);
        cargarStockDisponible();
    }

    private void cargarClientes(String rutASeleccionar) {
        try {
            List<Cliente> clientes = repository.listarClientes();
            cbCliente.getItems().setAll(clientes);
            if (rutASeleccionar != null) {
                clientes.stream()
                        .filter(c -> c.getRut().equalsIgnoreCase(rutASeleccionar))
                        .findFirst()
                        .ifPresent(c -> {
                            cbCliente.setValue(c);
                            seleccionarCliente();
                        });
            }
        } catch (SQLException e) {
            mostrarAlerta("Error al cargar clientes", e.getMessage());
        }
    }

    private void cargarStockDisponible() {
        try {
            stockDisponible.clear();
            for (Instrumento inst : repository.listarInstrumentos()) {
                if (Instrumento.ESTADO_DISPONIBLE.equals(inst.getEstado())) {
                    ItemStock item = new ItemStock(inst);
                    item.seleccionadoProperty().addListener((obs, oldV, newV) -> recalcularTotales());
                    stockDisponible.add(item);
                }
            }
            recalcularTotales();
        } catch (SQLException e) {
            mostrarAlerta("Error al cargar stock", e.getMessage());
        }
    }

    @FXML
    private void seleccionarCliente() {
        Cliente cliente = cbCliente.getValue();
        if (cliente == null) {
            arriendosPreviosCliente = 0;
        } else {
            try {
                arriendosPreviosCliente = repository.contarArriendosActivos(cliente.getRut());
            } catch (SQLException e) {
                arriendosPreviosCliente = 0;
                mostrarAlerta("Error", e.getMessage());
            }
        }
        lblArrendadosPrevios.setText("Instrumentos ya arrendados por este cliente: " + arriendosPreviosCliente);
        recalcularTotales();
    }

    private void recalcularTotales() {
        List<Instrumento> elegidos = obtenerSeleccionados();
        int totalAcumulado = arriendosPreviosCliente + elegidos.size();
        boolean aplicaDescuento = cbCliente.getValue() != null && totalAcumulado >= MINIMO_DESCUENTO;

        double totalDiario = 0;
        for (Instrumento inst : elegidos) {
            totalDiario += inst.calcularTarifaDiaria(aplicaDescuento);
        }

        lblSeleccionados.setText("Seleccionados: " + elegidos.size());
        lblTotalDiario.setText("Total diario estimado: " + formatoMoneda.format(totalDiario));

        if (aplicaDescuento && !elegidos.isEmpty()) {
            lblDescuento.setText("¡Descuento por volumen aplicado (10% por tener " + totalAcumulado + " arriendos)!");
        } else if (cbCliente.getValue() != null && !elegidos.isEmpty()) {
            int faltan = MINIMO_DESCUENTO - totalAcumulado;
            lblDescuento.setText("Faltan " + faltan + " instrumento(s) más para obtener 10% de descuento.");
        } else {
            lblDescuento.setText("");
        }
    }

    @FXML
    private void abrirNuevoCliente() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource(FXML_NUEVO_CLIENTE));
            Parent root = loader.load();

            ClienteFormController controller = loader.getController();
            controller.setRepository(repository);

            Stage stage = new Stage();
            stage.setTitle("Nuevo Cliente");
            stage.initModality(Modality.WINDOW_MODAL);
            stage.initOwner(btnNuevoCliente.getScene().getWindow());
            stage.setScene(new Scene(root));
            stage.setResizable(false);
            stage.showAndWait();

            if (controller.getClienteCreado() != null) {
                cargarClientes(controller.getClienteCreado().getRut());
            }
        } catch (IOException e) {
            mostrarAlerta("Error", "No se pudo abrir la ventana de Nuevo Cliente: " + e.getMessage());
        }
    }

    @FXML
    private void confirmarArriendo() {
        Cliente cliente = cbCliente.getValue();
        if (cliente == null) {
            mostrarAlerta("Validación", "Debe seleccionar un cliente.");
            return;
        }
        List<Instrumento> elegidos = obtenerSeleccionados();
        if (elegidos.isEmpty()) {
            mostrarAlerta("Validación", "Debe seleccionar al menos un instrumento disponible.");
            return;
        }

        try {
            for (Instrumento inst : elegidos) {
                repository.arrendarInstrumento(inst.getCodigo(), cliente.getRut());
            }
            confirmado = true;
            cerrarVentana();
        } catch (IllegalArgumentException | IllegalStateException | SQLException e) {
            mostrarAlerta("Error al registrar arriendo", e.getMessage());
        }
    }

    @FXML
    private void cancelar() {
        cerrarVentana();
    }

    public boolean isConfirmado() {
        return confirmado;
    }

    private List<Instrumento> obtenerSeleccionados() {
        List<Instrumento> lista = new ArrayList<>();
        for (ItemStock item : stockDisponible) {
            if (item.isSeleccionado()) {
                lista.add(item.getInstrumento());
            }
        }
        return lista;
    }

    private void mostrarAlerta(String titulo, String mensaje) {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle(titulo);
        alert.setHeaderText(null);
        alert.setContentText(mensaje);
        alert.showAndWait();
    }

    private void cerrarVentana() {
        ((Stage) btnCancelar.getScene().getWindow()).close();
    }

    public static class ItemStock {
        private final Instrumento instrumento;
        private final BooleanProperty seleccionado = new SimpleBooleanProperty(false);

        public ItemStock(Instrumento instrumento) {
            this.instrumento = instrumento;
        }

        public Instrumento getInstrumento() {
            return instrumento;
        }

        public boolean isSeleccionado() {
            return seleccionado.get();
        }

        public BooleanProperty seleccionadoProperty() {
            return seleccionado;
        }
    }
}