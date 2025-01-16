package com.gui.control;

import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

import java.io.IOException;

public class HelloApplication extends Application {
    @Override
    public void start(Stage stage) throws IOException {
        FXMLLoader fxmlLoader = new FXMLLoader(getClass().getResource("/com/gui/view/login.fxml"));

        Parent root = fxmlLoader.load();

        // Cargar la imagen del logo
        Image logo = new Image(getClass().getResource("/images/Octopus.png").toExternalForm());
        stage.getIcons().add(logo); // Aplicar el icono

        stage.setTitle("AquaCheck - Log In");                    // Cambia el título de la ventana
        stage.setScene(new Scene(root));
        stage.setResizable(true);
        stage.setMinHeight(865);
        stage.setMinWidth(800);
        stage.setMaximized(true);
        stage.show();
    }

    public static void main(String[] args) {
        launch();
    }
}