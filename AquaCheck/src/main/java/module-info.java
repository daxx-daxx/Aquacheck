module com.gui.view {
    requires javafx.fxml;
    requires javafx.controls;
    requires com.jfoenix;
    requires com.google.gson;
    requires java.mail;
    requires java.desktop;
    requires fontawesomefx;
    requires jbcrypt;
    requires org.mariadb.jdbc;

    opens com.gui.view to javafx.fxml;
    opens model to com.google.gson, javafx.base;
    exports com.gui.control;
    opens com.gui.control to javafx.fxml;
}