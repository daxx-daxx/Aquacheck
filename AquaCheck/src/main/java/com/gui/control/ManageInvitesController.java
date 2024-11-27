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

import java.util.Vector;

public class ManageInvitesController {
    // Atributos
    @FXML
    private VBox invitationListVBox;

    private User userFound;

    private boolean accepted = false;

    // Métodos
    public void addInvitationsToVBox() {
        int j = -1, indexUserSender = -1;
        for (int i = 0; i < userFound.getPendingInvitations().size(); i++) {
            int senderId = userFound.getPendingInvitations().get(i).getSenderId();
            String sensorKitId = userFound.getPendingInvitations().get(i).getSensorKitId();

            // Busca el nombre del quien te invitó
            String name = "Error", wellsName = "Error";
            Vector<User> usersList = JSonController.returnVectorFromJsonAArray();
            j = 0;
            boolean found = false;
            do {
                if (usersList.get(j).getId() == senderId){
                    name = usersList.get(j).getName();
                    indexUserSender = j;
                    j = 0;
                    do {
                        if (usersList.get(indexUserSender).getOwnedSensorsKits().get(j).getId().equals(sensorKitId)){
                            wellsName = usersList.get(indexUserSender).getOwnedSensorsKits().get(j).getName();
                            found = true;
                            break;
                        }
                        j++;
                    } while (j < usersList.get(indexUserSender).getOwnedSensorsKits().size());
                }
                j++;
            } while (j < usersList.size() & !found);

            // Crear el StackPane
            StackPane stackPane = new StackPane();
            stackPane.setPrefHeight(30);

            // Crear el Label
            Label label = new Label(name + " invited you to his " + wellsName + " Well");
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
                decline(stackPane, sensorKitId);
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
                accept(stackPane, sensorKitId);
            });

            // Agregar el Label y los botones al StackPane
            stackPane.getChildren().addAll(label, declineButton, acceptButton);

            // Agregar el StackPane al VBox
            invitationListVBox.getChildren().add(stackPane);
        }
    }

    private void accept(StackPane stackPane, String sensorKitId){
        accepted = true;
        Vector<User> usersList = JSonController.returnVectorFromJsonAArray();
        String[] senderIdSensorId = sensorKitId.split("-");
        int indexSenderUser = -1, indexReceiverUser = -1;
        for (int i = 0; i < usersList.size(); i++){
            if (usersList.get(i).getId() == Integer.parseInt(senderIdSensorId[0])){
                indexSenderUser = i;
            }
            else if (usersList.get(i).getId() == userFound.getId()){
                indexReceiverUser = i;
            }
        }

        // Mira lo relacionado al Sensor Kit
        SensorKit thisSensorKit = null;
        for (int i = 0; i < usersList.get(indexSenderUser).getOwnedSensorsKits().size(); i++){
            if (usersList.get(indexSenderUser).getOwnedSensorsKits().get(i).getId().equals(sensorKitId)){
                thisSensorKit = usersList.get(indexSenderUser).getOwnedSensorsKits().get(i);
            }
        }

        // Agrega el usuario al Sensor Kit como 'usersWithVisibleAcces' y actualiza el Sensor Kit del usuario owner
        thisSensorKit.getUsersEmailWithVisibleAcces().add(usersList.get(indexReceiverUser).getEmail());
        // Agrega el Sensor Kit al usuario que aceptó la invitación
        usersList.get(indexReceiverUser).getVisibleSensorsKits().add(thisSensorKit);

        // Elimina la invitacion
        int i = 0, indexInvitation = -1;
        do {
            if (userFound.getPendingInvitations().get(i).getSensorKitId().equals(sensorKitId)){indexInvitation = i; break;}
            i++;
        } while (i < userFound.getPendingInvitations().size());
        usersList.get(indexReceiverUser).getPendingInvitations().remove(indexInvitation);
        // Le quita la invitación al userFound
        userFound.getPendingInvitations().remove(indexInvitation);

        JSonController.vectorToJson(usersList);

        // Lo quita del panel VBox
        invitationListVBox.getChildren().remove(stackPane);
    }

    private void decline(StackPane stackPane, String sensorKitId){
        Vector<User> usersList = JSonController.returnVectorFromJsonAArray();
        int indexReceiverUser = -1;
        for (int i = 0; i < usersList.size(); i++){
            if (usersList.get(i).getId() == userFound.getId()){
                indexReceiverUser = i;
            }
        }

        // Elimina la invitacion
        int i = 0, indexInvitation = -1;
        do {
            if (userFound.getPendingInvitations().get(i).getSensorKitId().equals(sensorKitId)){indexInvitation = i; break;}
            i++;
        } while (i < userFound.getPendingInvitations().size());
        usersList.get(indexReceiverUser).getPendingInvitations().remove(indexInvitation);
        // Le quita la invitación al userFound
        userFound.getPendingInvitations().remove(indexInvitation);

        JSonController.vectorToJson(usersList);

        // Lo quita del panel VBox
        invitationListVBox.getChildren().remove(stackPane);
    }

    // Getters & Setters
    public void setUserFound(User newUserFound){userFound = newUserFound;}

    public boolean getAccepted(){return accepted;}
}
