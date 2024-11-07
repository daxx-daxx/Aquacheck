package com.gui.control;

import com.jfoenix.controls.JFXButton;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.stage.Stage;
import com.google.gson.Gson;
import java.util.Vector;
import java.util.Properties;

import model.User;

public class LoginController {
    // Atributos
    @FXML
    private TextField txtFieldEmail;

    @FXML
    private TextField txtFieldPassword;

    @FXML
    private Button btnContinue;

    @FXML
    private Button btnSignUp;

    @FXML
    private ImageView octopusEmail;

    @FXML
    private ImageView octopusPassword;

    // Métodos
    // Método que se ejecuta al iniciar
    @FXML
    public void initialize() {
        // Agregar un listener al txtFieldEmail
        txtFieldEmail.textProperty().addListener((observable, oldValue, newValue) -> {
            octopusEmail.setVisible(true);
            octopusPassword.setVisible(false);
        });
        // Agregar un listener al txtFieldPassword
        txtFieldPassword.textProperty().addListener((observable, oldValue, newValue) -> {
            octopusEmail.setVisible(false);
            octopusPassword.setVisible(true);
        });
    }

    // Método que se ejecuta al presionar el botón de 'Continue'
    @FXML
    private void continueButtonPressed() {
        String email = txtFieldEmail.getText();
        String password = txtFieldPassword.getText();
        User userFound = null;

        // Verifica que ninguno de los dos campos este vacío
        if (email.isEmpty() || password.isEmpty()) {
            // Poner contorno rojo
            txtFieldEmail.getStyleClass().add("red-border");
            txtFieldPassword.getStyleClass().add("red-border");
        } else {
            // Pasa el Json a un Vector
            Vector<User> usersList = JSonController.returnVectorFromJsonAArray();
            // Verifica que el email existe
            for (int i = 0; i < usersList.size(); i++){
                if (usersList.get(i).getEmail().equals(email)){
                    userFound = usersList.get(i);
                }
            }
            if (userFound == null) {
                // Poner contorno rojo
                txtFieldEmail.getStyleClass().add("red-border");
                txtFieldPassword.getStyleClass().add("red-border");
            }
            // Si se encontró el email, verificar si es su contraseña
            else {
                if (userFound.getPassword().equals(password)){
                    System.out.println("Entro");
                }
                else {
                    // Poner contorno rojo
                    txtFieldEmail.getStyleClass().add("red-border");
                    txtFieldPassword.getStyleClass().add("red-border");
                }
            }
        }
    }

    // Método que se ejecuta al presionar el botón de 'Sign Up'
    @FXML
    private void signUpButtonPressed() {
        try {
            // Cargar el contenido de la nueva ventana desde el archivo FXML
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/gui/view/sign-up.fxml"));
            Parent root = loader.load();

            // Obtener la ventana actual (Stage)
            Stage stage = (Stage) btnSignUp.getScene().getWindow();

            // Establecer la nueva escena en el Stage
            stage.setScene(new Scene(root));
            stage.setTitle("AquaCheck - Sign Up");  // Cambia el título de la ventana
            stage.show();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Método que se ejecuta al darle me olvide mi contraseña
    @FXML
    public void forgotMyPassword(){
        JSonController.sendEmail("email", "Recover Password", "Hi Diego, your password is: 12345");
    }
}