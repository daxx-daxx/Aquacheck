package com.gui.control;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;

public class SignOutController {

    @FXML
    private Label userNameLabel;

    @FXML
    private Button signOutButton;

    @FXML
    private void initialize() {
        userNameLabel.setText("John Doe"); // Aquí pon el nombre del usuario
    }

    @FXML
    private void signOut() {
        System.out.println("Signing out...");
        // Aquí implementa la lógica de cerrar sesión, como redirigir al login...
    }
}
