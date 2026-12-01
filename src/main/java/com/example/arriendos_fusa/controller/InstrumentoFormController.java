package com.example.arriendos_fusa.controller;

import com.example.arriendos_fusa.model.Cliente;
import com.example.arriendos_fusa.model.Instrumento;
import com.example.arriendos_fusa.model.InstrumentoCuerda;
import com.example.arriendos_fusa.model.InstrumentoTeclado;
import com.example.arriendos_fusa.model.InstrumentoViento;
import com.example.arriendos_fusa.repository.ArriendoRepository;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.TitledPane;
import javafx.stage.Stage;

import java.sql.SQLException;

public class InstrumentoFormController {

    @FXML private Label lblTitulo;
    @FXML private ComboBox<String> cmbTipo;
    @FXML private TextField txtCodigo;
    @FXML private TextField txtMarca;
    @FXML private TextField txtModelo;
    @FXML private TextField txtAnio;
    @FXML private TextField txtTarifaBase;
    @FXML private ComboBox<String> cmbEstado;

    @FXML private TitledPane paneCuerda;
    @FXML private TextField txtCantidadCuerdas;
    @FXML private CheckBox chkElectroacustico;

    @FXML private TitledPane paneViento;
    @FXML private ComboBox<String> cmbMaterial;
    @FXML private ComboBox<String> cmbAfinacion;

    @FXML private TitledPane paneTeclado;
    @FXML private TextField txtCantidadTeclas;
    @FXML private CheckBox chkSensibilidad;

    @FXML private Label lblError;
    @FXML private Button btnCancelar;
    @FXML private Button btnGuardar;

    private ArriendoRepository repository;
    private Instrumento instrumentoOriginal;
    private boolean guardado = false;

    @FXML
    public void initialize() {
        paneCuerda.managedProperty().bind(paneCuerda.visibleProperty());
        paneViento.managedProperty().bind(paneViento.visibleProperty());
        paneTeclado.managedProperty().bind(paneTeclado.visibleProperty());

        cmbTipo.getItems().setAll("Cuerda", "Viento", "Teclado");
        cmbEstado.getItems().setAll(
                Instrumento.ESTADO_DISPONIBLE,
                Instrumento.ESTADO_MANTENCION
        );

        // Verifica que estos valores coincidan con las validaciones de tu InstrumentoViento.java
        cmbMaterial.getItems().setAll(
                InstrumentoViento.MATERIAL_LATON,
                InstrumentoViento.MATERIAL_MADERA,
                InstrumentoViento.MATERIAL_PLATA
        );

        cmbAfinacion.getItems().setAll(
                InstrumentoViento.AFINACION_DO,
                InstrumentoViento.AFINACION_SI_BEMOL,
                InstrumentoViento.AFINACION_MI_BEMOL
        );

        cmbTipo.getSelectionModel().selectFirst();
        cmbEstado.getSelectionModel().select(Instrumento.ESTADO_DISPONIBLE);
        actualizarPanelesSubtipo();
    }

    public void inicializar(ArriendoRepository repository, Instrumento instrumento) {
        this.repository = repository;
        this.instrumentoOriginal = instrumento;

        if (instrumento == null) {
            lblTitulo.setText("Registrar Instrumento");
            txtCodigo.setDisable(false);
            cmbTipo.setDisable(false);
        } else {
            lblTitulo.setText("Editar Instrumento");
            txtCodigo.setText(instrumento.getCodigo());
            txtCodigo.setDisable(true);
            cmbTipo.setValue(instrumento.getTipo());
            cmbTipo.setDisable(true); // No cambiar subtipo en edición (tablas hijas distintas)

            txtMarca.setText(instrumento.getMarca());
            txtModelo.setText(instrumento.getModelo());
            txtAnio.setText(String.valueOf(instrumento.getAnioFabricacion()));
            txtTarifaBase.setText(String.valueOf((long) instrumento.getTarifaBaseDiaria()));

            if (Instrumento.ESTADO_ARRENDADO.equals(instrumento.getEstado())) {
                cmbEstado.getItems().setAll(
                        Instrumento.ESTADO_ARRENDADO,
                        Instrumento.ESTADO_DISPONIBLE,
                        Instrumento.ESTADO_MANTENCION
                );
            }
            cmbEstado.setValue(instrumento.getEstado());

            if (instrumento instanceof InstrumentoCuerda) {
                InstrumentoCuerda c = (InstrumentoCuerda) instrumento;
                txtCantidadCuerdas.setText(String.valueOf(c.getCantidadCuerdas()));
                chkElectroacustico.setSelected(c.isElectroacustico());
            } else if (instrumento instanceof InstrumentoViento) {
                InstrumentoViento v = (InstrumentoViento) instrumento;
                cmbMaterial.setValue(v.getMaterial());
                cmbAfinacion.setValue(v.getAfinacion());
            } else if (instrumento instanceof InstrumentoTeclado) {
                InstrumentoTeclado t = (InstrumentoTeclado) instrumento;
                txtCantidadTeclas.setText(String.valueOf(t.getCantidadTeclas()));
                chkSensibilidad.setSelected(t.isSensibilidadTacto());
            }
            actualizarPanelesSubtipo();
        }
    }

    @FXML
    private void onTipoCambiado() {
        actualizarPanelesSubtipo();
        if (lblTitulo.getScene() != null && lblTitulo.getScene().getWindow() instanceof Stage) {
            lblTitulo.getScene().getWindow().sizeToScene();
        }
    }

    private void actualizarPanelesSubtipo() {
        String tipo = cmbTipo.getValue();
        paneCuerda.setVisible("Cuerda".equals(tipo));
        paneViento.setVisible("Viento".equals(tipo));
        paneTeclado.setVisible("Teclado".equals(tipo));
    }

    @FXML
    private void onGuardar() {
        lblError.setText("");
        try {
            String tipo = cmbTipo.getValue();
            String codigo = txtCodigo.getText();
            String marca = txtMarca.getText();
            String modelo = txtModelo.getText();
            int anio = parsearEntero(txtAnio.getText(), "Año de fabricación");
            double tarifaBase = parsearDouble(txtTarifaBase.getText(), "Tarifa base");
            String estado = cmbEstado.getValue();

            // Si dejó de estar arrendado (devolución manual al editar), liberamos el cliente
            Cliente cliente = (instrumentoOriginal != null && Instrumento.ESTADO_ARRENDADO.equals(estado))
                    ? instrumentoOriginal.getCliente()
                    : null;

            Instrumento instrumento;
            if ("Cuerda".equals(tipo)) {
                int cuerdas = parsearEntero(txtCantidadCuerdas.getText(), "Cantidad de cuerdas");
                boolean electro = chkElectroacustico.isSelected();
                instrumento = new InstrumentoCuerda(codigo, marca, modelo, anio, tarifaBase, estado, cliente, cuerdas, electro);
            } else if ("Viento".equals(tipo)) {
                String material = cmbMaterial.getValue();
                String afinacion = cmbAfinacion.getValue();
                instrumento = new InstrumentoViento(codigo, marca, modelo, anio, tarifaBase, estado, cliente, material, afinacion);
            } else if ("Teclado".equals(tipo)) {
                int teclas = parsearEntero(txtCantidadTeclas.getText(), "Cantidad de teclas");
                boolean sensibilidad = chkSensibilidad.isSelected();
                instrumento = new InstrumentoTeclado(codigo, marca, modelo, anio, tarifaBase, estado, cliente, teclas, sensibilidad);
            } else {
                throw new IllegalArgumentException("Debe seleccionar un tipo de instrumento.");
            }

            if (instrumentoOriginal == null) {
                repository.registrarInstrumento(instrumento);
            } else {
                repository.actualizarInstrumento(instrumento);
            }

            guardado = true;
            cerrarVentana();
        } catch (IllegalArgumentException | SQLException e) {
            lblError.setText(e.getMessage());
        }
    }

    @FXML
    private void onCancelar() {
        cerrarVentana();
    }

    public boolean isGuardado() {
        return guardado;
    }

    private int parsearEntero(String texto, String campo) {
        try {
            return Integer.parseInt(texto.trim());
        } catch (Exception e) {
            throw new IllegalArgumentException("El campo '" + campo + "' debe ser un número entero válido.");
        }
    }

    private double parsearDouble(String texto, String campo) {
        try {
            return Double.parseDouble(texto.trim().replace(",", "."));
        } catch (Exception e) {
            throw new IllegalArgumentException("El campo '" + campo + "' debe ser un número válido.");
        }
    }

    private void cerrarVentana() {
        ((Stage) btnCancelar.getScene().getWindow()).close();
    }
}