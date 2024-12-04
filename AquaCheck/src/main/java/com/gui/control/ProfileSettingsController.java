package com.gui.control;

import javafx.fxml.FXML;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

public class ProfileSettingsController {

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
    private PasswordField txtFieldPasswordConfirmation;

    @FXML
    private void saveChanges() {
        String name = txtName.getText();
        String surname = txtSurname.getText();
        String email = txtEmail.getText();
        String phone = txtPhone.getText();
        String password = txtFieldPassword.getText();
        String passwordConfirmation = txtFieldPasswordConfirmation.getText();

        // Guardar en el JSON...
    }
}
