package com.gui.control;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import model.User;

import java.util.Vector;

public class AddVisitorController {
    // Atributos
    @FXML
    private Button btnAddVisitor;

    @FXML
    private TextField txtFieldEmail;
    private User userFound;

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

        if (!emailExists) { // Borra el !
            // Obtener el Stage actual (ventana)
            Stage stage = (Stage) btnAddVisitor.getScene().getWindow();
            // Cerrar la ventana
            stage.close();
        }
        else {visitorEmail = "Error";}
    }

    // Método para devolver el valor a la ventana principal
    public String getTextFieldValue() {
        return visitorEmail;
    }
    // Getters & Setters
    public void setUserFound(User userFound){this.userFound = userFound;}
}