package com.gui.control;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Modality;
import javafx.stage.Stage;
import model.User;

public class TechnicianWaterSourcesController {
    // Atributos
    private User userFound;

    // Métodos
    @FXML
    public void settings(){
        // Carga la ventana interna - secundaria
        try {
            // Cargar el contenido de la nueva ventana desde el archivo FXML
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/gui/view/editProfile.fxml"));
            Parent root = loader.load();

            // Obtener el controlador de la ventana secundaria
            ProfileSettingsController secondaryController = loader.getController();
            secondaryController.setUserFound(userFound);
            secondaryController.initializeManually();

            // Crear un nuevo Stage (ventana)
            Stage newStage = new Stage();
            newStage.setTitle("AquaCheck - Settings");
            newStage.setScene(new Scene(root));

            // Configurar la ventana como modal (bloquea interacción con otras ventanas)
            newStage.initModality(Modality.APPLICATION_MODAL);

            // Mostrar la ventana encima
            newStage.showAndWait(); // Bloquea hasta que se cierre

            // Obtener el valor del TextField de la ventana secundaria
            //clickedBtn = secondaryController.getClickedBtn();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}