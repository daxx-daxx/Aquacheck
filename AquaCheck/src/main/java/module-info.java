module com.gui.login {
    requires javafx.fxml;
    requires javafx.controls;
    requires com.jfoenix;
    requires com.google.gson;

    opens com.gui.view to javafx.fxml;
    opens model to com.google.gson;
    exports com.gui.control;
    opens com.gui.control to javafx.fxml;
}
