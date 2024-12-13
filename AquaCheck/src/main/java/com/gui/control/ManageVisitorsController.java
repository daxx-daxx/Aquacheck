package com.gui.control;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.stage.Stage;
import model.SensorKit;
import model.User;

import java.util.Vector;

public class ManageVisitorsController {
    // Atributos
    @FXML
    private Button btnAddVisitor;

    @FXML
    private VBox visitorListVBox;

    private SensorKit sensorKit;

    private User userFound;

    private BasicUserController ba;

    private BasicUserHistoryController ba2;

    // Métodos
    public void addVisitorToVBox(Vector<String> emails){
        if (emails != null) {
            for (int i = 0; i < emails.size(); i++) {
                StackPane stackPane = new StackPane();
                stackPane.setPrefHeight(30);
                stackPane.setId("stackpane-" + emails.get(i));

                // Crear el Label
                Label label = new Label(emails.get(i));
                label.setFont(new Font(18));
                StackPane.setAlignment(label, Pos.CENTER_LEFT);

                // Crear el Button
                Button removeButton = new Button("Remove");
                // Configurar fx:id
                removeButton.setId("removeButton-" + emails.get(i));
                // Le da un evento on action
                removeButton.setOnAction(event -> {
                    deleteButtonPressed(stackPane);
                });

                removeButton.setMaxHeight(30);
                removeButton.setMaxWidth(100);
                removeButton.getStyleClass().add("cancelButton");
                removeButton.getStylesheets().add(getClass().getResource("/css/addVisitor.css").toExternalForm());
                StackPane.setAlignment(removeButton, Pos.CENTER_RIGHT);

                // Agregar el Label y el Button como hijos del StackPane
                stackPane.getChildren().addAll(label, removeButton);

                visitorListVBox.getChildren().add(stackPane);
            }
        }
    }

    public void deleteButtonPressed(StackPane stackPane){
        // Obtener el email del usario a eliminar
        String[] parts = stackPane.getId().split("-");
        String emailToDelete = parts[1];
        int sensorIndex = -1;

        // Ver el id del Sensor Kit
        for (int i = 0; i < userFound.getOwnedSensorsKits().size(); i++){
            if (userFound.getOwnedSensorsKits().get(i).getId().equals(sensorKit.getId())){
                sensorIndex = i;
            }
        }

        // Actualizar la base de datos
        Vector<User> usersList = JSonController.returnVectorFromJsonAArray();
        for (int i = 0; i < usersList.size(); i++){
            if (usersList.get(i).getEmail().equals(emailToDelete)){
                // Ver el index del Sensor Kit dentro del usuario que se le quitará
                for (int j = 0; j < usersList.get(i).getVisibleSensorsKits().size(); j++){
                    if (usersList.get(i).getVisibleSensorsKits().get(j).getId().equals(sensorKit.getId())){
                        usersList.get(i).getVisibleSensorsKits().remove(j);
                    }
                }
            }
            else if (usersList.get(i).getId() == userFound.getId()){
                usersList.get(i).getOwnedSensorsKits().get(sensorIndex).getUsersEmailWithVisibleAcces().remove(emailToDelete);
            }
        }
        sensorKit.getUsersEmailWithVisibleAcces().remove(emailToDelete);
        JSonController.vectorToJson(usersList);

        // Lo quita del panel VBox
        visitorListVBox.getChildren().remove(stackPane);
    }

    @FXML
    public void addVisitorPressed(){
        // Cerrar la ventana actual
        Stage currentStage = (Stage) btnAddVisitor.getScene().getWindow();
        currentStage.close();

        // Hilo principal (Código que afecta a la UI)
        if (ba != null) {
            Platform.runLater(() -> {
                ba.addVisitor();
            });
        } else if (ba2 != null) {
            Platform.runLater(() -> {
                ba2.addVisitor();
            });
        }
    }

    // Getters & Setters
    public void setSensorKit(SensorKit newSensorKit){sensorKit = newSensorKit;}
    public void setUserFound(User newUser){userFound = newUser;}
    public void setBasicUserController(BasicUserController b){ba = b;}
    public void setBasicUserHistoryController(BasicUserHistoryController b){ba2 = b;}
    public SensorKit getSensorKit(){return sensorKit;}
}
