package com.gui.control;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.stage.Stage;

import java.nio.Buffer;

public class DeleteConfirmationController {
    // Atributos
    @FXML
    private Label lblTitle;

    @FXML
    private Label lblQuestion;

    @FXML
    private Label lblWarning;

    @FXML
    private Button btnDelete;

    private boolean delete;
    // Métodos
    public void initializeManually(char removeDelete) {
        delete = false;
        if (removeDelete == 'r'){
            lblTitle.setText("Confirm Removal");
            lblQuestion.setText("Are you sure you want to remove this water source?");
            lblWarning.setText("If you leave as a visitor, you will only be able to rejoin if you are invited again.");
            btnDelete.setText("Remove");
        }
    }

    @FXML
    private void cancel(){
        delete = false;
        // Obtener el Stage actual (ventana)
        Stage stage = (Stage) btnDelete.getScene().getWindow();
        // Cerrar la ventana
        stage.close();
    }

    @FXML
    private void delete(){
        delete = true;
        // Obtener el Stage actual (ventana)
        Stage stage = (Stage) btnDelete.getScene().getWindow();
        // Cerrar la ventana
        stage.close();
    }

    // Getters & Setters
    public boolean getDelete(){return delete;}
}