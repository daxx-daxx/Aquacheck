module aquacheck.control {
    requires javafx.controls;
    requires javafx.fxml;
    requires java.sql;
    requires com.google.gson;
    requires com.jfoenix;

    opens aquacheck.control to javafx.fxml;
    exports aquacheck.control;
}