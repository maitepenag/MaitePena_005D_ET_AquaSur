module com.example.aquasur_et {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens com.example.aquasur_et to javafx.fxml;
    exports com.example.aquasur_et;
}