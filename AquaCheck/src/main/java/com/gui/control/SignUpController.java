package com.gui.control;

import de.jensd.fx.glyphs.fontawesome.FontAwesomeIcon;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;

import java.sql.SQLException;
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
    private PasswordField txtFieldPassword;

    @FXML
    private TextField txtFieldVisiblePassword;

    @FXML
    private PasswordField txtFieldPasswordConfirmation;

    @FXML
    private TextField txtFieldVisiblePasswordConfirmation;

    @FXML
    private Button btnLogIn;

    @FXML
    private ImageView octopusEmail;

    @FXML
    private ImageView octopusPassword;

    @FXML
    private FontAwesomeIcon eyeIcon;

    @FXML
    private HBox passwordStrengthBox;

    @FXML
    private Rectangle bar1;

    @FXML
    private Rectangle bar2;

    @FXML
    private Rectangle bar3;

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

            if (!newValue.isEmpty()) {
                passwordStrengthBox.setVisible(true);
                updatePasswordStrength(newValue);
            } else {
                passwordStrengthBox.setVisible(false);
            }
        });
        // Agregar un listener al txtFieldPasswordConfirmation
        txtFieldPasswordConfirmation.textProperty().addListener((observable, oldValue, newValue) -> {
            octopusEmail.setVisible(false);
            octopusPassword.setVisible(true);
        });
        // Agregar un listener al txtFieldVisiblePassword
        txtFieldVisiblePassword.textProperty().addListener((observable, oldValue, newValue) -> {
            octopusEmail.setVisible(false);
            octopusPassword.setVisible(true);

            if (!newValue.isEmpty()) {
                passwordStrengthBox.setVisible(true);
                updatePasswordStrength(newValue);
            } else {
                passwordStrengthBox.setVisible(false);
            }
        });
        // Agregar un listener al txtFieldVisiblePasswordConfirmation
        txtFieldVisiblePasswordConfirmation.textProperty().addListener((observable, oldValue, newValue) -> {
            octopusEmail.setVisible(false);
            octopusPassword.setVisible(true);
        });
    }

    // Método que se ejecuta al presionar el botón 'Sign Up'
    @FXML
    private void signUpButtonPressed() {
        int validaciones = 0;   // Cada dato comprobado correctamente le agrega +1
        String name = txtFieldName.getText().trim();
        String surname = txtFieldSurname.getText().trim();
        String phone = txtFieldPhone.getText().trim();
        String email = txtFieldEmail.getText().trim().toLowerCase();
        String password = txtFieldPassword.getText().trim();
        String passwordConfirmation = txtFieldPasswordConfirmation.getText().trim();
        String visiblePassword = txtFieldVisiblePassword.getText().trim();
        String visiblePasswordConfirmation = txtFieldVisiblePasswordConfirmation.getText().trim();

        // Condición que comprueba que no hay números en el nombre y que no este vacío
        if (!name.isEmpty() & JSonController.noNumbers(name)){txtFieldName.getStyleClass().remove("red-border");validaciones++;}
        else {
            // Verifica que el borde rojo no haya sido agregado aún
            if (!txtFieldName.getStyleClass().contains("red-border")){
                txtFieldName.getStyleClass().add("red-border");
            }
        }

        // Condición que comprueba que no hay números en el apellido y que no este vacío
        if (!surname.isEmpty() & JSonController.noNumbers(surname)){txtFieldSurname.getStyleClass().remove("red-border");validaciones++;}
        else {
            // Verifica que el borde rojo no haya sido agregado aún
            if (!txtFieldSurname.getStyleClass().contains("red-border")){
                txtFieldSurname.getStyleClass().add("red-border");
            }
        }

        // Condición que comprueba que el teléfono solo son números o '+' y que hay más de 7 dígitos
        if (JSonController.onlyNumbers(phone) & phone.length() > 7){txtFieldPhone.getStyleClass().remove("red-border");validaciones++;}
        else {
            // Verifica que el borde rojo no haya sido agregado aún
            if (!txtFieldPhone.getStyleClass().contains("red-border")){
                txtFieldPhone.getStyleClass().add("red-border");
            }
        }

        // Condición que comprueba que el email no este vacío, que tenga '@' y que no haya sido utilizado por otro usuario
        boolean emailUsado = false;
        // Pasa el Json a un Vector
        Vector<User> usersList = ConnectionDB.selectUsers();
        if (!email.isEmpty() && email.indexOf('@') != -1 && !JSonController.hasInvalidCharacters(email)) {
            // Verifica que el email no haya sido usado
            for (int i = 0; i < usersList.size(); i++){
                if (usersList.get(i).getEmail().equals(email)) {
                    emailUsado = true;
                }
            }
            if (!emailUsado) {txtFieldEmail.getStyleClass().remove("red-border");validaciones++;}
            else {
                // Verifica que el borde rojo no haya sido agregado aún
                if (!txtFieldEmail.getStyleClass().contains("red-border")){
                    txtFieldEmail.getStyleClass().add("red-border");
                }
            }
        }
        else {
            // Verifica que el borde rojo no haya sido agregado aún
            if (!txtFieldEmail.getStyleClass().contains("red-border")){
                txtFieldEmail.getStyleClass().add("red-border");
            }
        }

        // Condición que comprueba que la contraseña tiena al menos 5 caracteres y que las dos contraseñas coinciden
        if ((password.length() > 4 || visiblePassword.length() > 4) & (password.equals(passwordConfirmation) || visiblePassword.equals(visiblePasswordConfirmation))){
            txtFieldPassword.getStyleClass().remove("red-border");
            txtFieldVisiblePassword.getStyleClass().remove("red-border");
            txtFieldPasswordConfirmation.getStyleClass().remove("red-border");
            txtFieldVisiblePasswordConfirmation.getStyleClass().remove("red-border");
            validaciones++;
        }
        else {
            // Verifica que el borde rojo no haya sido agregado aún
            if (!txtFieldPassword.getStyleClass().contains("red-border")){
                txtFieldPassword.getStyleClass().add("red-border");
                txtFieldPasswordConfirmation.getStyleClass().add("red-border");
                txtFieldVisiblePassword.getStyleClass().add("red-border");
                txtFieldVisiblePasswordConfirmation.getStyleClass().add("red-border");
            }
        }

        // Condición que comprueba que todos los datos han sido comprobados
        if (validaciones == 5) {
            // Actualiza la base de datos con el nuevo usuario
            // Por defecto el rol es: visitorUser, luego se puede modificar
            //usersList.add(new User(JSonController.generateUniqueIdUsers(JSonController.returnVectorFromJsonAArray()), name, surname, "visitorUser", email, JSonController.hashPassword(password), phone));
            //JSonController.vectorToJson(usersList);
            try {
                ConnectionDB.insertUser(name, surname, "visitorUser", email, JSonController.hashPassword(password), phone);
            } catch (SQLException e) {
                e.printStackTrace();
            }

            // Carga la siguiente ventana si están correctos los datos
            try {
                // Cargar el contenido de la nueva ventana desde el archivo FXML
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/gui/view/kitQuestion.fxml"));
                Parent root = loader.load();

                // Obtiene el controlador de la nueva ventana y le pasa el nombre del usuario
                KitQuestionController controller = loader.getController();
                controller.setName(name);
                controller.setTextLabel();
                controller.setEmail(email);

                // Obtener la ventana actual (Stage)
                Stage stage = (Stage) btnLogIn.getScene().getWindow();

                // Start fade-out transition
                JSonController.createTransition(stage, "AquaCheck - Sensor Kit", root).play();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    // Método que se ejecuta al presionar el botón de 'Log In'
    @FXML
    private void logInButtonPressed() {
        JSonController.openNewWindow("AquaCheck - Log In","/com/gui/view/login.fxml", btnLogIn);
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

            // Mostrar la confirmación de la contraseña como texto (en un TextField visible)
            txtFieldPasswordConfirmation.setVisible(false);
            txtFieldVisiblePasswordConfirmation.setText(txtFieldPasswordConfirmation.getText());
            txtFieldVisiblePasswordConfirmation.setVisible(true);

            // Icono
            eyeIcon.setGlyphName("EYE_SLASH");  // EYE_DROPPER
            eyeOpen = false;
        }
        else {
            // Volver a mostrar la contraseña como puntos
            txtFieldVisiblePassword.setVisible(false);
            txtFieldPassword.setText(txtFieldVisiblePassword.getText());
            txtFieldPassword.setVisible(true);

            // Volver a mostrar la confirmación de la contraseña como puntos
            txtFieldVisiblePasswordConfirmation.setVisible(false);
            txtFieldPasswordConfirmation.setText(txtFieldVisiblePasswordConfirmation.getText());
            txtFieldPasswordConfirmation.setVisible(true);

            // Icono
            eyeIcon.setGlyphName("EYE");
            eyeOpen = true;
        }
    }

    private void updatePasswordStrength(String password) {
        passwordStrengthBox.setVisible(true);
        int strength = calculatePasswordStrength(password);

        // Color por default: roojo
        bar1.setFill(javafx.scene.paint.Color.RED);
        bar2.setVisible(false);
        bar3.setVisible(false);

        // Actyaliza los colores basado en el nivel de 'strength'
        if (strength == 1) {
            bar1.setFill(javafx.scene.paint.Color.YELLOW);
            bar2.setFill(javafx.scene.paint.Color.YELLOW);
            bar2.setVisible(true);
        } else if (strength == 2) {
            bar1.setFill(javafx.scene.paint.Color.GREEN);
            bar2.setFill(javafx.scene.paint.Color.GREEN);
            bar3.setFill(javafx.scene.paint.Color.GREEN);
            bar2.setVisible(true);
            bar3.setVisible(true);
        }
    }

    private int calculatePasswordStrength(String password) {
        int strength = 0;
        // Mínimo 8 caracteres
        if (password.length() >= 8) strength++;
        // Chequea si contiene algún caracter especial
        if (password.matches(".*[!¡¿?@#$€%^&*♥()\\[\\]].*")) strength++;
        return strength;
    }
}