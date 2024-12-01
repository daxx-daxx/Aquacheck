package com.gui.control;

import com.jfoenix.controls.JFXButton;
import javafx.beans.binding.Bindings;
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
import de.jensd.fx.glyphs.fontawesome.FontAwesomeIcon;

import model.User;

public class LoginController {
    // Atributos
    @FXML
    private TextField txtFieldEmail;

    @FXML
    private PasswordField txtFieldPassword;

    @FXML
    private Button btnContinue;

    @FXML
    private Button btnSignUp;

    @FXML
    private ImageView octopusEmail;

    @FXML
    private ImageView octopusPassword;

   @FXML
   private FontAwesomeIcon eyeIcon;

    @FXML
    private TextField txtFieldVisiblePassword; // Un TextField visible para la contraseña

   private boolean eyeOpen = true;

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
        // Agregar un listener al txtFieldVisiblePassword
        txtFieldVisiblePassword.textProperty().addListener((observable, oldValue, newValue) -> {
            octopusEmail.setVisible(false);
            octopusPassword.setVisible(true);
        });
    }

    // Método que se ejecuta al presionar el botón de 'Continue'
    @FXML
    private void continueButtonPressed() {
        String email = txtFieldEmail.getText();
        String password = txtFieldPassword.getText();
        String passwordVisible = txtFieldVisiblePassword.getText();
        User userFound = null;

        // Verifica que ninguno de los dos campos este vacío
        if (email.isEmpty() || password.isEmpty()) {
            // Poner contorno rojo
            txtFieldEmail.getStyleClass().add("red-border");
            txtFieldPassword.getStyleClass().add("red-border");
            txtFieldVisiblePassword.getStyleClass().add("red-border");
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
                txtFieldVisiblePassword.getStyleClass().add("red-border");
            }
            // Si se encontró el email, verificar si es su contraseña
            else {
                if (userFound.getPassword().equals(password) || (userFound.getPassword().equals(passwordVisible))){
                    // Carga la siguiente ventana si están correctos los datos
                    try {
                        if (userFound.getRole().equals("basicUser")){
                            // Cargar el contenido de la nueva ventana desde el archivo FXML
                            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/gui/view/basicUser.fxml"));
                            Parent root = loader.load();

                            // Obtiene el controlador de la nueva ventana y le pasa el nombre del usuario
                            BasicUserController controller = loader.getController();
                            controller.setEmail(email);
                            controller.hiJohn();
                            controller.initializeManually();

                            // Obtener la ventana actual (Stage)
                            Stage stage = (Stage) btnContinue.getScene().getWindow();
                            // Le da un stylesheet a la escena
                            stage.getScene().getStylesheets().add(getClass().getResource("/css/basicUserStyle.css").toExternalForm());
                            // Start fade-out transition
                            JSonController.createTransition(stage, "AquaCheck - Basic User", root).play();
                        }
                        else if (userFound.getRole().equals("visitorUser")){
                            // Cargar el contenido de la nueva ventana desde el archivo FXML
                            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/gui/view/visitorUser.fxml"));
                            Parent root = loader.load();

                            // Obtiene el controlador de la nueva ventana y le pasa el nombre del usuario
                            VisitorUserController controller = loader.getController();
                            controller.setEmail(email);
                            controller.hiJohn();
                            controller.initializeManually();

                            // Obtener la ventana actual (Stage)
                            Stage stage = (Stage) btnContinue.getScene().getWindow();
                            // Le da un stylesheet a la escena
                            stage.getScene().getStylesheets().add(getClass().getResource("/css/basicUserStyle.css").toExternalForm());
                            // Start fade-out transition
                            JSonController.createTransition(stage, "AquaCheck - Visitor User", root).play();
                        }
                        else {
                            // Tech User (role: technicianUser)
                            // Cargar el contenido de la nueva ventana desde el archivo FXML
                            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/gui/view/reports.fxml"));
                            Parent root = loader.load();

                            // Obtiene el controlador de la nueva ventana y le pasa el nombre del usuario

                            // Obtener la ventana actual (Stage)
                            Stage stage = (Stage) btnContinue.getScene().getWindow();
                            // Start fade-out transition
                            JSonController.createTransition(stage, "AquaCheck - Tech User", root).play();
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
                else {
                    // Poner contorno rojo
                    txtFieldEmail.getStyleClass().add("red-border");
                    txtFieldPassword.getStyleClass().add("red-border");
                    txtFieldVisiblePassword.getStyleClass().add("red-border");
                }
            }
        }
    }

    // Método que se ejecuta al presionar el botón de 'Sign Up'
    @FXML
    private void signUpButtonPressed() {
        JSonController.openNewWindow("AquaCheck - Sign Up","/com/gui/view/sign-up.fxml", btnSignUp);
    }

    // Método que se ejecuta al presionar el botón de 'Forgot Password'
    @FXML
    private void forgotPasswordButtonPressed() {
        JSonController.openNewWindow("AquaCheck - Forgot Password","/com/gui/view/forgotPassword.fxml", btnSignUp);
    }

    // Método que se ejecuta al presionar el botón de 'terms and conditions'
    @FXML
    public void termsAndConditions() {
        JSonController.openLink("https://sites.google.com/view/aquacheck-terms-conditions/inicio");
    }

    // Método que se ejecuta al presionar el botón de 'privacy policy'
    @FXML
    public void privacyPolicy() {
        JSonController.openLink("https://sites.google.com/view/aquacheck-privacy-policy/inicio");
    }

    // Método que se ejecuta al presionar el ícono del ojo (on mouse clicked)
    @FXML
    public void passwordEye() {
        if (eyeOpen){
            // Mostrar la contraseña como texto (en un TextField visible)
            txtFieldPassword.setVisible(false);
            txtFieldVisiblePassword.setText(txtFieldPassword.getText());
            txtFieldVisiblePassword.setVisible(true);

            // Icono
            eyeIcon.setGlyphName("EYE_SLASH");  // EYE_DROPPER
            eyeOpen = false;
        }
        else {
            // Volver a mostrar la contraseña como puntos
            txtFieldVisiblePassword.setVisible(false);
            txtFieldPassword.setText(txtFieldVisiblePassword.getText());
            txtFieldPassword.setVisible(true);

            // Icono
            eyeIcon.setGlyphName("EYE");
            eyeOpen = true;
        }
    }
}