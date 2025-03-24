package com.gui.control;

import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import model.SensorKit;
import model.User;
import model.View;
import model.WaterSource;

import java.sql.SQLException;
import java.util.Vector;

public class ManageInvitesController {
    // Atributos
    @FXML
    private VBox invitationListVBox;

    private User userFound;

    private boolean accepted = false;

    // Métodos
    public void addInvitationsToVBox() {
        Vector<View> viewsList = ConnectionDB.selectViews();
        Vector<User> usersList = ConnectionDB.selectUsers();
        Vector<WaterSource> waterSourcesList = ConnectionDB.selectWaterSources();

        for (int i = 0; i < userFound.getPendingInvitations().size(); i++) {
            int waterSourceId = userFound.getPendingInvitations().get(i).getWaterSourceId();

            // Busca el nombre del quien te invitó
            String username = "Error", wellsName = "Error";
            int j = 0, idUserSender = -1;
            do {
                if (viewsList.get(j).getIdWaterSource() == waterSourceId && viewsList.get(j).getRelationWithWaterSource() == 0) {
                    idUserSender = viewsList.get(j).getIdUser();
                    break;
                }
                j++;
            } while (j < viewsList.size());

            j = 0;
            do {
                if (usersList.get(j).getId() == idUserSender) {
                    username = usersList.get(j).getName();
                }
                j++;
            } while (j < usersList.size());

            // Busca el nombre del water source
            j = 0;
            do {
                if (waterSourcesList.get(j).getId() == waterSourceId) {
                    wellsName = waterSourcesList.get(j).getName();
                }
                j++;
            } while (j < waterSourcesList.size());

            // Crear el StackPane
            StackPane stackPane = new StackPane();
            stackPane.setPrefHeight(30);

            // Crear el Label
            Label label = new Label(username + " invited you to his " + wellsName + " Well");
            label.setFont(new Font(18));
            StackPane.setAlignment(label, Pos.CENTER_LEFT);

            // Crear el botón "Decline"
            Button declineButton = new Button("Decline");
            declineButton.setMaxHeight(30);
            declineButton.setMaxWidth(100);
            declineButton.getStyleClass().add("cancelButton");
            declineButton.getStylesheets().add(getClass().getResource("/css/addVisitor.css").toExternalForm());
            StackPane.setAlignment(declineButton, Pos.CENTER_RIGHT);

            // Evento on action para el botón "Decline"
            declineButton.setOnAction(event -> {
                decline(stackPane, waterSourceId, userFound.getId());
            });

            // Crear el botón "Accept"
            Button acceptButton = new Button("Accept");
            acceptButton.setMaxHeight(30);
            acceptButton.setMaxWidth(100);
            acceptButton.getStyleClass().add("addVisitorButton");
            acceptButton.getStylesheets().add(getClass().getResource("/css/addVisitor.css").toExternalForm());
            StackPane.setAlignment(acceptButton, Pos.CENTER_RIGHT);

            // Configurar margen para el botón "Accept"
            StackPane.setMargin(acceptButton, new Insets(0, 110, 0, 0));

            // Evento on action para el botón "Accept"
            acceptButton.setOnAction(event -> {
                accept(stackPane, waterSourceId, userFound.getId());
            });

            // Agregar el Label y los botones al StackPane
            stackPane.getChildren().addAll(label, declineButton, acceptButton);

            // Agregar el StackPane al VBox
            invitationListVBox.getChildren().add(stackPane);
        }
    }

    private void accept(StackPane stackPane, int waterSourceId, int userId){
        accepted = true;

        // Actualiza la relación con la fuente de agua a '2', osea usuario visitante
        try {
            ConnectionDB.updateRelationWithWaterSource(userId, waterSourceId, 2);
        } catch (SQLException e) {
            e.printStackTrace();
        }

        // Lo quita del panel VBox
        invitationListVBox.getChildren().remove(stackPane);
    }

    private void decline(StackPane stackPane, int waterSourceId, int userId) {
        // Actualiza la relación con la fuente de agua a invitación rechazada
        try {
            ConnectionDB.updateRelationWithWaterSource(userId, waterSourceId, 3);
        } catch (SQLException e) {
            e.printStackTrace();
        }

        // Lo quita del panel VBox
        invitationListVBox.getChildren().remove(stackPane);
    }

    // Getters & Setters
    public void setUserFound(User newUserFound){userFound = newUserFound;}

    public boolean getAccepted(){return accepted;}
}
