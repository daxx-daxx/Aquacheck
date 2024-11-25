package com.gui.control;

import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import model.User;

import java.util.function.Consumer;

public class AddWaterSourceController {
    // Atributos
    @FXML
    private Button btnAddWaterSource;

    @FXML
    private Label lblWaterSourceAlreadyExists;

    @FXML
    private TextField txtFieldWaterSource;

    private User userFound;

    private String waterSourceValue = "Error";

    // Métodos
    @FXML
    public void addWaterSource(){
        boolean nameAlreadyExists = false;
        // Obtiene el valor del TextField
        waterSourceValue = (txtFieldWaterSource.getText()).trim();

        // Verifica que hayas escrito algo
        if (waterSourceValue.isEmpty()){nameAlreadyExists = true;}
        // Verifica que no exista el nombre
        for (int i = 0; i < userFound.getOwnedSensorsKits().size(); i++){
            if (userFound.getOwnedSensorsKits().get(i).getName().toUpperCase().equals(waterSourceValue.toUpperCase())){
                nameAlreadyExists = true;
                lblWaterSourceAlreadyExists.setVisible(true);
            }
        }

        if (!nameAlreadyExists) {
            // Obtener el Stage actual (ventana)
            Stage stage = (Stage) btnAddWaterSource.getScene().getWindow();
            // Cerrar la ventana
            stage.close();
        }
        else {waterSourceValue = "Error";txtFieldWaterSource.getStyleClass().add("red-border");}
    }

    // Método para devolver el valor a la ventana principal
    public String getTextFieldValue() {
        return waterSourceValue;
    }
    public void setUserFound(User userFound){this.userFound = userFound;}
}