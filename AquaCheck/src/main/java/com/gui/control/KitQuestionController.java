package com.gui.control;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import model.User;

import java.util.Vector;

public class KitQuestionController {
    // Atributos
    private String name;

    private String email;

    @FXML
    private Label lblQuestion;

    @FXML
    private Button btnSi;

    @FXML
    private Button btnNo;

    // Métodos
    // Método que se ejecuta al iniciar encargado de escribir el nombre más la pregunta en el label
    @FXML
    public void setTextLabel() {
        lblQuestion.setText(name + ", do you have the sensor kit?");
    }

    // Método al presionar el botón 'Sí', lo convierte a Basic User
    @FXML
    public void siButtonPressed(){
        // Actualiza tu role de visitorUser a basicUser
        Vector<User> usersList = JSonController.returnVectorFromJsonAArray();
        // Verifica que el email existe
        for (int i = 0; i < usersList.size(); i++){
            if (usersList.get(i).getEmail().equals(email)){
                usersList.get(i).setRole("basicUser");
                JSonController.vectorToJson(usersList);
            }
        }

        JSonController.openNewWindow("AquaCheck","/com/gui/view/basicUser.fxml", btnSi);
    }

    // Método al presionar el botón 'No'
    @FXML
    public void noButtonPressed(){
        // Actualiza tu role de client a visitorUser
    }

    // Métodos Getters & Setters
    public void setName(String newName){name = newName;}
    public void setEmail(String newEmail){email = newEmail;}
}
