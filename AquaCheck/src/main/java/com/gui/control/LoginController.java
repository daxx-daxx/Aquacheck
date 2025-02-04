package com.gui.control;

import javafx.animation.TranslateTransition;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.image.ImageView;
import javafx.stage.Stage;
import java.util.Vector;
import de.jensd.fx.glyphs.fontawesome.FontAwesomeIcon;

import javafx.util.Duration;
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
    private Button btnForgotPswd;

    @FXML
    private ImageView octopusEmail;

    @FXML
    private ImageView octopusPassword;

   @FXML
   private FontAwesomeIcon eyeIcon;

    @FXML
    private TextField txtFieldVisiblePassword; // Un TextField visible para la contraseña

    @FXML
    private Label lblCounter;

    private int errorsCounter;

    private int waitTime = 0;  // segundos

    private boolean eyeOpen = true;

    // Métodos
    // Método que se ejecuta al iniciar
    @FXML
    public void initialize() {
        // Inicializa los errores para el contador
        errorsCounter = 0;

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

    // Método que inhabilita por X segundos los TextFields
    private void errorPause() {
        // Deshabilita los TextFiels y Habilita el Label Contador
        btnContinue.setDisable(true);
        lblCounter.setVisible(true);
        txtFieldVisiblePassword.setDisable(true);
        btnSignUp.setDisable(true);
        btnForgotPswd.setDisable(true);

        txtFieldEmail.setEditable(false);
        txtFieldPassword.setEditable(false);

        // Agrega un minuto al contador
        if (waitTime == 0) {waitTime += 60;}          // Intento 01 - 1m
        else if (waitTime == 60) {waitTime += 120;}   // Intento 02 - 3m
        else if (waitTime == 180) {waitTime = -1;}    // Intento 03 - For ever & ever

        if (waitTime != -1) {
            new Thread(() -> {
                for (int i = waitTime; i >= 0; i--) {
                    int seconds = i; // Variable final para usar en la lambda
                    Platform.runLater(() -> lblCounter.setText(seconds + "s")); // Actualizar en el hilo JavaFX
                    try {
                        Thread.sleep(1000); // Pausa de 1 segundo
                    } catch (InterruptedException e) {
                        e.printStackTrace();
                    }
                }
                // Reactiva los TextFields después de los 60s y Deshabilita el Label Contador
                Platform.runLater(() -> {
                    btnContinue.setDisable(false);
                    lblCounter.setVisible(false);
                    txtFieldVisiblePassword.setDisable(false);
                    btnSignUp.setDisable(false);
                    btnForgotPswd.setDisable(false);

                    txtFieldEmail.setEditable(true);
                    txtFieldPassword.setEditable(true);
                });
            }).start();
            // Restaura los 3 intentos
            errorsCounter = 0;
        } else {
            lblCounter.setText("Too many attempts. You are now permanently locked out. Contact administrator.");
        }
    }

    // Método que se ejecuta al presionar el botón de 'Continue'
    @FXML
    private void continueButtonPressed() {
        String email = txtFieldEmail.getText().toLowerCase();
        String password;
        // Mira cual TextField es donde se ingreso la última contraseña
        if (eyeOpen) {
            password = txtFieldPassword.getText();
        } else {password = txtFieldVisiblePassword.getText();}
        User userFound = null;

        // Verifica que ninguno de los dos campos este vacío
        if (email.isEmpty() || password.isEmpty()) {
            // Maneja los errores
            errorsCounter++;
            if (errorsCounter == 3) {errorPause();}
            else {lblCounter.setVisible(true);lblCounter.setText("Incorrect Credentials " +  (3 - errorsCounter) + " Attempts Left");}
            // Poner contorno rojo
            txtFieldEmail.getStyleClass().add("red-border");
            txtFieldPassword.getStyleClass().add("red-border");
            txtFieldVisiblePassword.getStyleClass().add("red-border");
            shakeForm();
        } else {
            // Pasa el Json a un Vector
            Vector<User> usersList = JSonController.returnVectorFromJsonAArray();
            // Verifica que el email existe
            for (int i = 0; i < usersList.size(); i++){
                if (usersList.get(i).getEmail().equals(email)) {
                    userFound = usersList.get(i);
                }
            }
            if (userFound == null) {
                // Maneja los errores
                errorsCounter++;
                if (errorsCounter == 3){errorPause();}
                else {lblCounter.setVisible(true);lblCounter.setText("Incorrect Credentials " +  (3 - errorsCounter) + " Attempts Left");}
                // Poner contorno rojo
                txtFieldEmail.getStyleClass().add("red-border");
                txtFieldPassword.getStyleClass().add("red-border");
                txtFieldVisiblePassword.getStyleClass().add("red-border");
                shakeForm();
            }
            // Si se encontró el email, verificar si es su contraseña
            else {
                if (JSonController.verifyPassword(password, userFound.getPassword())) {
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

                            // Obtener el controlador de la ventana secundaria
                            ReportsController secondaryController = loader.getController();
                            secondaryController.setEmail(email);
                            secondaryController.initializeManually();

                            // Obtener la ventana actual (Stage)
                            Stage stage = (Stage) btnContinue.getScene().getWindow();
                            // Start fade-out transition
                            JSonController.createTransition(stage, "AquaCheck - Technician User", root).play();
                        }
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                }
                else {
                    // Maneja los errores
                    errorsCounter++;
                    if (errorsCounter == 3) {errorPause();}
                    else {
                        lblCounter.setVisible(true);
                        lblCounter.setText("Incorrect Credentials " +  (3 - errorsCounter) + " Attempts Left");
                    }
                    // Poner contorno rojo
                    txtFieldEmail.getStyleClass().add("red-border");
                    txtFieldPassword.getStyleClass().add("red-border");
                    txtFieldVisiblePassword.getStyleClass().add("red-border");
                    shakeForm();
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

    // Método para añadir el efecto de sacudida
    private void shakeForm() {
        TranslateTransition transition = new TranslateTransition(Duration.millis(50), txtFieldPassword.getParent());
        transition.setFromX(0);
        transition.setByX(10);
        transition.setCycleCount(6);
        transition.setAutoReverse(true);
        transition.play();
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