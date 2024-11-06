module org.example.aquacheck_clean {
    requires javafx.controls;
    requires javafx.fxml;
    requires com.jfoenix;
    requires com.google.gson;
    requires org.controlsfx.controls;

    exports org.example.aquacheck_clean.model;
    opens org.example.aquacheck_clean.model to javafx.fxml;
    exports org.example.aquacheck_clean.control;
    opens org.example.aquacheck_clean.control to javafx.fxml;
}