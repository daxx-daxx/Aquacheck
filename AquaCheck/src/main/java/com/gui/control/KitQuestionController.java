package com.gui.control;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;

public class KitQuestionController {
    // Atributos
    private String name;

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

    // Método al presionar el botón 'Sí'
    @FXML
    public void siButtonPressed(){

    }

    // Método al presionar el botón 'No'
    @FXML
    public void noButtonPressed(){

    }

    // Métodos Getters & Setters
    public void setName(String newName){name = newName;}
}
