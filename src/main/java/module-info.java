module com.example.aquasur_et {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;

    opens com.example.aquasur_et to javafx.fxml;
    opens com.example.aquasur_et.controller to javafx.fxml;
    opens com.example.aquasur_et.model to javafx.base;

    exports com.example.aquasur_et;
}