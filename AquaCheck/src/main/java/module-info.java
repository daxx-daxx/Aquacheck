module com.gui.login {
    requires javafx.fxml;
    requires com.jfoenix;
    requires javafx.controls;
    requires com.google.gson;

    opens com.gui.view to javafx.fxml;
    opens model to com.google.gson;                 // Abre el paquete 'model' para Gson
    exports com.gui.control;
    opens com.gui.control to javafx.fxml;
}