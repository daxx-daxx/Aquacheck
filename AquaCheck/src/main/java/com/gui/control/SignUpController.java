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
}