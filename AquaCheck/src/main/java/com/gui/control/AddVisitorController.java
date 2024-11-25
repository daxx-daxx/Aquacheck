package com.gui.control;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import model.SensorKit;
import model.User;

import java.util.Vector;

public class AddVisitorController {
    // Atributos
    @FXML
    private Button btnAddVisitor;

    @FXML
    private TextField txtFieldEmail;

    @FXML
    private Label lblVisitorEmailIncorrect;

    private SensorKit actualSensorKit;

    private String visitorEmail = "Error";

    // Métodos
    @FXML
    public void addVisitor(){
        // Obtiene el valor del TextField
        boolean emailExists = false;
        visitorEmail = (txtFieldEmail.getText()).trim();

        // Verifica que existe el email
        Vector<User> usersList = JSonController.returnVectorFromJsonAArray();
        for (int i = 0; i < usersList.size(); i++){
            if (usersList.get(i).getEmail().equals(visitorEmail)){
                emailExists = true;
            }
        }

        if (emailExists) {
            // Verifica que no este añadido anteriormente
            for (int i = 0; i < actualSensorKit.getUsersEmailWithVisibleAcces().size(); i++) {
                if (visitorEmail.equals(actualSensorKit.getUsersEmailWithVisibleAcces().get(i))){
                    emailExists = false;
                }
            }

            if (emailExists){
                // Obtener el Stage actual (ventana)
                Stage stage = (Stage) btnAddVisitor.getScene().getWindow();
                // Cerrar la ventana
                stage.close();
            }
            else {
                lblVisitorEmailIncorrect.setText("User already added");
                lblVisitorEmailIncorrect.setVisible(true);
                visitorEmail = "Error";
                txtFieldEmail.getStyleClass().add("red-border");}
        }
        else {
            lblVisitorEmailIncorrect.setText("No users found with " + visitorEmail + " email");
            lblVisitorEmailIncorrect.setVisible(true);
            visitorEmail = "Error";
            txtFieldEmail.getStyleClass().add("red-border");}
    }

    // Método para devolver el valor a la ventana principal
    public String getTextFieldValue() {
        return visitorEmail;
    }
    // Getters & Setters
    public void setActualSensorKit(SensorKit actualSensorKit){this.actualSensorKit = actualSensorKit;}
}