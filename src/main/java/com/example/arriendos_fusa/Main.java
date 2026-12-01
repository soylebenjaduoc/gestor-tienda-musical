package com.example.arriendos_fusa;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.stage.Stage;

import java.io.IOException;
import java.net.URL;

public class Main extends Application {

    @Override
    public void start(Stage stage) throws IOException {
        URL fxmlUrl = Main.class.getResource("/com/example/arriendos_fusa/gestionInventario.fxml");
        if (fxmlUrl == null) {
            throw new IllegalStateException("No se encontró gestionInventario.fxml en resources/com/example/arriendos_fusa/.");
        }

        FXMLLoader fxmlLoader = new FXMLLoader(fxmlUrl);
        Scene scene = new Scene(fxmlLoader.load());

        stage.setTitle("Arriendos Fusa - Gestión de Inventario");
        stage.setScene(scene);
        stage.setMinWidth(950);
        stage.setMinHeight(600);
        stage.show();
    }

    public static void main(String[] args) {
        launch(args);
    }
}