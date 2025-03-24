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

import java.sql.SQLException;
import java.util.Vector;

public class ManageVisitorsController {
    // Atributos
    @FXML
    private Button btnAddVisitor;

    @FXML
    private VBox visitorListVBox;

    private SensorKit waterSource;

    private User userFound;

    private BasicUserController ba;

    private BasicUserHistoryController ba2;

    // Métodos
    public void addVisitorToVBox(Vector<String> emails) {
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

    public void deleteButtonPressed(StackPane stackPane) {
        // Obtener el email del usario a eliminar
        String[] parts = stackPane.getId().split("-");
        String emailToDelete = parts[1];
        int idUserToDelete = -1;

        // Ver el id del usuario a eliminar
        Vector<User> usersList = ConnectionDB.selectUsers();
        for (int i = 0; i < usersList.size(); i++) {
            if (usersList.get(i).getEmail().equals(emailToDelete)) {
                idUserToDelete = usersList.get(i).getId();
            }
        }

        // Actualizar la BD
        try {
            ConnectionDB.updateRelationWithWaterSource(idUserToDelete, waterSource.getId(), 4);
        } catch (SQLException e) {
            e.printStackTrace();
        }

        waterSource.getUsersEmailWithVisibleAcces().remove(emailToDelete);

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
    public void setSensorKit(SensorKit newWaterSource){waterSource = newWaterSource;}
    public void setUserFound(User newUser){userFound = newUser;}
    public void setBasicUserController(BasicUserController b){ba = b;}
    public void setBasicUserHistoryController(BasicUserHistoryController b){ba2 = b;}
    public SensorKit getWaterSource(){return waterSource;}
}
