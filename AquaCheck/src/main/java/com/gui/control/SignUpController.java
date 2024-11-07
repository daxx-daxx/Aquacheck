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

import model.User;

public class SignUpController {
    // Atributos
    @FXML
    private TextField txtFieldName;

    @FXML
    private TextField txtFieldSurname;

    @FXML
    private TextField txtFieldPhone;

    @FXML
    private TextField txtFieldEmail;

    @FXML
    private TextField txtFieldPassword;

    @FXML
    private Button btnContinue;

    @FXML
    private Button btnLogIn;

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
        // Agregar un listener al txtFieldName
        txtFieldName.textProperty().addListener((observable, oldValue, newValue) -> {
            octopusEmail.setVisible(true);
            octopusPassword.setVisible(false);
        });
        // Agregar un listener al txtFieldSurname
        txtFieldSurname.textProperty().addListener((observable, oldValue, newValue) -> {
            octopusEmail.setVisible(true);
            octopusPassword.setVisible(false);
        });
        // Agregar un listener al txtFielPhone
        txtFieldPhone.textProperty().addListener((observable, oldValue, newValue) -> {
            octopusEmail.setVisible(true);
            octopusPassword.setVisible(false);
        });
        // Agregar un listener al txtFieldPassword
        txtFieldPassword.textProperty().addListener((observable, oldValue, newValue) -> {
            octopusEmail.setVisible(false);
            octopusPassword.setVisible(true);
        });
    }

    // Método que se ejecuta al presionar el botón 'Sign Up'
    @FXML
    private void signUpButtonPressed() {
        int validaciones = 0;   // Cada dato comprobado correctamente le agrega +1
        String name = txtFieldName.getText();
        String surname = txtFieldSurname.getText();
        String phone = txtFieldPhone.getText();
        String email = txtFieldEmail.getText();
        String password = txtFieldPassword.getText();

        // Condición que comprueba que no hay números en el nombre y que no este vacío
        if (!name.isEmpty() & noNumbers(name)){txtFieldName.getStyleClass().remove("red-border");validaciones++;}
        else {txtFieldName.getStyleClass().add("red-border");}

        // Condición que comprueba que no hay números en el apellido y que no este vacío
        if (!surname.isEmpty() & noNumbers(surname)){txtFieldSurname.getStyleClass().remove("red-border");validaciones++;}
        else {txtFieldSurname.getStyleClass().add("red-border");}

        // Condición que comprueba que el teléfono solo son números o '+' y que hay más de 7 dígitos
        if (onlyNumbers(phone) & phone.length() > 7){txtFieldPhone.getStyleClass().remove("red-border");validaciones++;}
        else {txtFieldPhone.getStyleClass().add("red-border");}

        // Condición que comprueba que el email no este vacío y que no haya sido utilizado por otro usuario
        boolean emailUsado = false;
        // Pasa el Json a un Vector
        Vector<User> usersList = JSonController.returnVectorFromJsonAArray();
        if (!email.isEmpty()){
            // Verifica que el email no haya sido usado
            for (int i = 0; i < usersList.size(); i++){
                if (usersList.get(i).getEmail().equals(email)){
                    emailUsado = true;
                }
            }
            if (!emailUsado){txtFieldEmail.getStyleClass().remove("red-border");validaciones++;}
            else {txtFieldEmail.getStyleClass().add("red-border");}
        }
        else {txtFieldEmail.getStyleClass().add("red-border");}

        // Condición que comprueba que la contraseña tiena al menos 5 caracteres
        if (password.length() > 4){txtFieldPassword.getStyleClass().remove("red-border");validaciones++;}
        else {txtFieldPassword.getStyleClass().add("red-border");}

        // Condición que comprueba que todos los datos han sido comprobados
        if (validaciones == 5) {
            // Actualiza la base de datos con el nuevo usuario
            usersList.add(new User(usersList.size() + 1, name, surname, "client", email, password, phone));
            JSonController.vectorToJson(usersList);

            // Carga la siguiente ventana si están correctos los datos
            try {
                // Cargar el contenido de la nueva ventana desde el archivo FXML
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/gui/view/kitQuestion.fxml"));
                Parent root = loader.load();

                // Obtiene el controlador de la nueva ventana y le pasa el nombre del usuario
                KitQuestionController controller = loader.getController();
                controller.setName(name);
                controller.setTextLabel();

                // Obtener la ventana actual (Stage)
                Stage stage = (Stage) btnLogIn.getScene().getWindow();

                // Establecer la nueva escena en el Stage
                stage.setScene(new Scene(root));
                stage.setTitle("AquaCheck - Sensor Kit");  // Cambia el título de la ventana
                stage.show();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    // Método que se ejecuta al presionar el botón de 'Log In'
    @FXML
    private void logInButtonPressed() {
        try {
            // Cargar el contenido de la nueva ventana desde el archivo FXML
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/gui/view/login.fxml"));
            Parent root = loader.load();

            // Obtiene el controlador de la nueva ventana
            LoginController controller = loader.getController();

            // Obtener la ventana actual (Stage)
            Stage stage = (Stage) btnLogIn.getScene().getWindow();

            // Establecer la nueva escena en el Stage
            stage.setScene(new Scene(root));
            stage.setTitle("AquaCheck - Log In");  // Cambia el título de la ventana
            stage.show();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Método que comprueba que un String no tiene números
    public boolean noNumbers(String texto) {
        for (int i = 0; i < texto.length(); i++) {
            if (Character.isDigit(texto.charAt(i))) {
                return false;       // Si encuentra un número, retorna false
            }
        }
        return true;                // Retorna true si no hay números
    }

    // Método que comprueba que el String son solo números o el caracter '+'
    public boolean onlyNumbers(String texto) {
        for (int i = 0; i < texto.length(); i++) {
            char c = texto.charAt(i);
            if (!Character.isDigit(c) && c != '+') {
                return false;       // Retorna false si encuentra un carácter distinto de dígito o '+'
            }
        }
        return true;                // Retorna true si solo hay números o '+'
    }
}