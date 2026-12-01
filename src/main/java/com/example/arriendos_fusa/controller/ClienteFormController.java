package com.example.arriendos_fusa.controller;

import com.example.arriendos_fusa.model.Cliente;
import com.example.arriendos_fusa.repository.ArriendoRepository;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

import java.sql.SQLException;

public class ClienteFormController {

    @FXML private TextField txtRut;
    @FXML private TextField txtNombre;
    @FXML private TextField txtTelefono;
    @FXML private TextField txtCorreo;
    @FXML private Label lblMensajeError;
    @FXML private Button btnCancelar;
    @FXML private Button btnGuardar;

    private ArriendoRepository repository;
    private Cliente clienteCreado;

    public void setRepository(ArriendoRepository repository) {
        this.repository = repository;
    }

    @FXML
    private void guardarCliente() {
        lblMensajeError.setText("");
        try {
            Cliente nuevo = new Cliente(
                    txtRut.getText(),
                    txtNombre.getText(),
                    txtTelefono.getText(),
                    txtCorreo.getText()
            );
            repository.registrarCliente(nuevo);
            this.clienteCreado = nuevo;
            cerrarVentana();
        } catch (IllegalArgumentException | SQLException e) {
            lblMensajeError.setText(e.getMessage());
        }
    }

    @FXML
    private void cancelar() {
        cerrarVentana();
    }

    public Cliente getClienteCreado() {
        return clienteCreado;
    }

    private void cerrarVentana() {
        ((Stage) btnCancelar.getScene().getWindow()).close();
    }
}