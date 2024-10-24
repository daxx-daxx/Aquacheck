module aquacheck.aquacheck {
    requires javafx.controls;
    requires javafx.fxml;


    opens aquacheck.aquacheck to javafx.fxml;
    exports aquacheck.aquacheck;
}