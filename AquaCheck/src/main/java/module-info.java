module aquacheck.control {
    requires javafx.controls;
    requires javafx.fxml;

    opens aquacheck.control to javafx.fxml;
    exports aquacheck.control;
}
