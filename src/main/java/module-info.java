module com.example.arriendos_fusa {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens com.example.arriendos_fusa to javafx.fxml;
    opens com.example.arriendos_fusa.controller to javafx.fxml;
    opens com.example.arriendos_fusa.model to javafx.base;

    exports com.example.arriendos_fusa;
    exports com.example.arriendos_fusa.controller;
    exports com.example.arriendos_fusa.model;
}