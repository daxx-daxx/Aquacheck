package com.gui.control;

import de.jensd.fx.glyphs.fontawesome.FontAwesomeIcon;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import model.User;

import java.util.Vector;

import static com.gui.control.JSonController.hasInvalidCharacters;

public class ProfileSettingsController {
    // Atributos
    @FXML
    private TextField txtName;

    @FXML
    private TextField txtSurname;

    @FXML
    private TextField txtEmail;

    @FXML
    private TextField txtPhone;

    @FXML
    private PasswordField txtFieldPassword;

    @FXML
    private TextField txtFieldVisiblePassword;

    @FXML
    private PasswordField txtFieldPasswordConfirmation;

    @FXML
    private TextField txtFieldVisiblePasswordConfirmation;

    @FXML
    private Label lblResult;

    private User userFound;

    private boolean eyeOpen = true;

    @FXML
    private FontAwesomeIcon eyeIcon;

    // Métodos
    public void initializeManually() {
        // Pone los TextField's con los datos del usuario actual
        txtName.setText(userFound.getName());
        txtSurname.setText(userFound.getSurname());
        txtEmail.setText(userFound.getEmail());
        txtPhone.setText(userFound.getPhone());

        // Vacía el Label
        lblResult.setText("");
    }

    @FXML
    public void saveChanges() {
        boolean dataUpdated = false;
        int userIndex = -1;
        String name = txtName.getText();
        String surname = txtSurname.getText();
        String email = txtEmail.getText().toLowerCase();
        String phone = txtPhone.getText();

        String password = null;
        String passwordConfirmation = null;
        if (eyeOpen) {   // Por defecto
            password = txtFieldPassword.getText();
            passwordConfirmation = txtFieldPasswordConfirmation.getText();
        }
        else {
            password = txtFieldVisiblePassword.getText();
            passwordConfirmation = txtFieldVisiblePasswordConfirmation.getText();
        }

        // Encuentra el index del usuario
        Vector<User> usersList = JSonController.returnVectorFromJsonAArray();
        int i = 0;
        do {
            if (usersList.get(i).getId() == userFound.getId()) {
                userIndex = i;
                break;
            }
            i++;
        } while (i < usersList.size());

        // Verifica si se cambio de name y lo cambia si es válido
        if (!name.isEmpty() & !name.equals(userFound.getName())) {
            if (JSonController.noNumbers(name)) {
                usersList.get(userIndex).setName(name);
                txtName.getStyleClass().remove("red-border");
                dataUpdated = true;
            } else {
                // Verifica que el borde rojo no este ya añadido
                if (!txtName.getStyleClass().contains("red-border")) {
                    txtName.getStyleClass().add("red-border");
                }
            }
        }

        // Verifica si se cambio de surname y lo cambia si es válido
        if (!surname.isEmpty() & !surname.equals(userFound.getSurname())) {
            if (JSonController.noNumbers(surname)) {
                usersList.get(userIndex).setSurname(surname);
                txtSurname.getStyleClass().remove("red-border");
                dataUpdated = true;
            } else {
                // Verifica que el borde rojo no este ya añadido
                if (!txtSurname.getStyleClass().contains("red-border")) {
                    txtSurname.getStyleClass().add("red-border");
                }
            }
        }

        // Verifica si se cambio de phone y lo cambia si es válido
        if (!phone.isEmpty() & !phone.equals(userFound.getPhone())) {
            if (JSonController.onlyNumbers(phone) & phone.length() > 7) {
                usersList.get(userIndex).setPhone(phone);
                txtPhone.getStyleClass().remove("red-border");
                dataUpdated = true;
            } else {
                // Verifica que el borde rojo no este ya añadido
                if (!txtPhone.getStyleClass().contains("red-border")) {
                    txtPhone.getStyleClass().add("red-border");
                }
            }
        }

        // Verifica si se cambio de email y lo cambia si es válido
        if (!email.isEmpty() & !email.equals(userFound.getEmail())) {
            // Condición que comprueba que incluye el caracter '@'
            if (email.indexOf('@') == -1) {
                // Label Resultado
                lblResult.setText("Missing '@' in the email address.");
                lblResult.setStyle("-fx-text-fill: red;");

                // Verifica que el borde rojo no este ya añadido
                if (!txtEmail.getStyleClass().contains("red-border")) {
                    txtEmail.getStyleClass().add("red-border");
                }
            }
            else {
                if (hasInvalidCharacters(email)) {
                    // Label Resultado
                    lblResult.setText("The email address contains invalid characters.");
                    lblResult.setStyle("-fx-text-fill: red;");

                    // Verifica que el borde rojo no este ya añadido
                    if (!txtEmail.getStyleClass().contains("red-border")) {
                        txtEmail.getStyleClass().add("red-border");
                    }
                }
                else {
                    // Condición que comprueba que el email no haya sido utilizado por otro usuario
                    boolean emailUsado = false;
                    // Verifica que el email no haya sido usado
                    for (i = 0; i < usersList.size(); i++) {
                        if (usersList.get(i).getEmail().equals(email)) {
                            emailUsado = true;
                        }
                    }
                    if (!emailUsado) {
                        usersList.get(userIndex).setEmail(email);
                        txtEmail.getStyleClass().remove("red-border");
                        dataUpdated = true;
                    } else {
                        // Label Resultado
                        lblResult.setText("This email address is currently registered with another account.");
                        lblResult.setStyle("-fx-text-fill: red;");

                        // Verifica que el borde rojo no este ya añadido
                        if (!txtEmail.getStyleClass().contains("red-border")) {
                            txtEmail.getStyleClass().add("red-border");
                        }
                    }
                }
            }
        }

        // Verifica que ambas contraseñas sean iguales y lo cambia si es válido
        if (!password.isEmpty() || !passwordConfirmation.isEmpty()) {
            if (password.length() > 4 & password.equals(passwordConfirmation)) {
                usersList.get(userIndex).setPassword(JSonController.hashPassword(password));
                txtFieldPassword.getStyleClass().remove("red-border");
                txtFieldPasswordConfirmation.getStyleClass().remove("red-border");
                txtFieldVisiblePassword.getStyleClass().remove("red-border");
                txtFieldVisiblePasswordConfirmation.getStyleClass().remove("red-border");
                dataUpdated = true;
            } else {
                // Verifica que el borde rojo no este ya añadido
                if (!txtFieldPassword.getStyleClass().contains("red-border")) {
                    txtFieldPassword.getStyleClass().add("red-border");
                    txtFieldPasswordConfirmation.getStyleClass().add("red-border");
                    txtFieldVisiblePassword.getStyleClass().add("red-border");
                    txtFieldVisiblePasswordConfirmation.getStyleClass().add("red-border");
                }
            }
        }

        if (dataUpdated) {
            // Label Resultado
            lblResult.setText("Information updated successfully!");
            lblResult.setStyle("-fx-text-fill: green;");
            // Guardar en el JSON
            JSonController.vectorToJson(usersList);
        }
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

    // Setters & Getters
    public void setUserFound(User newUserFound){this.userFound = newUserFound;}
}