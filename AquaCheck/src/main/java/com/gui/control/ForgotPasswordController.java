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
        String email = txtFieldEmail.getText().toLowerCase();
        String name = "";
        String password = "";
        String newPassword = "";
        boolean userFound = false;

        Vector<User> usersList = JSonController.returnVectorFromJsonAArray();

        for (int i = 0; i < usersList.size(); i++){
            // Si encuentra el email, le manda a su email su contraseña
            if (usersList.get(i).getEmail().equals(email)){
                userFound = true;
                name = usersList.get(i).getName();
                newPassword = JSonController.generateRandomString(8);

                // Cambia la contraseña del usuario
                usersList.get(i).setPassword(JSonController.hashPassword(newPassword));
                JSonController.vectorToJson(usersList);

                JSonController.sendEmail(email, "Recover Password", "Hi " + name + ", your new password is: " + newPassword);
            }
        }
        if (!userFound){
            // Verifica que el borde rojo no haya sido agregado aún
            if (!txtFieldEmail.getStyleClass().contains("red-border")) {
                txtFieldEmail.getStyleClass().add("red-border");
            }
        }
        else {txtFieldEmail.getStyleClass().remove("red-border");}
    }

    // Método que se ejecuta al presionar el botón de 'Log In'
    @FXML
    private void logInButtonPressed() {
        JSonController.openNewWindow("AquaCheck - Log In","/com/gui/view/login.fxml", btnLogIn);
    }
}
