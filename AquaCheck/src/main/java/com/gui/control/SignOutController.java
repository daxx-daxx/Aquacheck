package com.gui.control;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.stage.Stage;

public class SignOutController {
    // Atributos
    @FXML
    private Label userNameLabel;

    @FXML
    private Button btnSignOut;

    private String userName;

    private boolean clickedBtn;

    // Métodos
    @FXML
    public void initializeManually() {
        // Aquí pone el nombre del usuario
        userNameLabel.setText(userName);
        clickedBtn = false;
    }

    @FXML
    private void signOut() {
        clickedBtn = true;
        // Obtener el Stage actual (ventana)
        Stage stage = (Stage) btnSignOut.getScene().getWindow();
        // Cerrar la ventana
        stage.close();
    }

    // Getters & Setters
    public void setUserName(String newUserName) {this.userName = newUserName;}
    public boolean getClickedBtn(){return clickedBtn;}
}
