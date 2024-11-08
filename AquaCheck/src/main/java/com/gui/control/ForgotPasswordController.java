package com.gui.control;

import javafx.application.Application;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import model.User;
import java.util.Vector;

public class ForgotPasswordController {
    // Atributos
    @FXML
    private Button btnLogIn;

    @FXML
    private Button btnContinue;

    @FXML
    private TextField txtFieldEmail;

    // Métodos
    // Método que se ejecuta al presionar el botón de 'Continue'
    @FXML
    public void forgotMyPassword(){
        String email = txtFieldEmail.getText();
        String name = "";
        String password = "";
        boolean userFound = false;

        Vector<User> usersList = JSonController.returnVectorFromJsonAArray();

        for (int i = 0; i < usersList.size(); i++){
            // Si encuentra el email, le manda a su email su contraseña
            if (usersList.get(i).getEmail().equals(email)){
                userFound = true;
                name = usersList.get(i).getName();
                password = usersList.get(i).getPassword();
                JSonController.sendEmail(email, "Recover Password", "Hi " + name + ", your password is: " + password);
            }
        }
        if (!userFound){txtFieldEmail.getStyleClass().add("red-border");}
        else {txtFieldEmail.getStyleClass().remove("red-border");}
    }

    // Método que se ejecuta al presionar el botón de 'Log In'
    @FXML
    private void logInButtonPressed() {
        JSonController.openNewWindow("AquaCheck - Log In","/com/gui/view/login.fxml", btnLogIn);
    }
}
