module com.example.arriendos_fusa {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;


    opens com.example.arriendos_fusa to javafx.fxml;
    exports com.example.arriendos_fusa;
}