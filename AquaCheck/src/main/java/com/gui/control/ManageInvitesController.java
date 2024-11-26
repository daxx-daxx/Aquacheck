package com.gui.control;

import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;

import java.util.Vector;

public class ManageInvitesController {
    // Atributos
    @FXML
    private VBox invitationListVBox;

    // Métodos
    public void addInvitationsToVBox() {
        String name = "John", wellsNamwe = "Something";

        // Crear el StackPane
        StackPane stackPane = new StackPane();
        stackPane.setPrefHeight(30);
        stackPane.setId("stackpane-");

        // Crear el Label
        Label label = new Label(name + " invited you to his " + wellsNamwe + "Well");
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
            decline(stackPane);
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
            accept(stackPane);
        });

        // Agregar el Label y los botones al StackPane
        stackPane.getChildren().addAll(label, declineButton, acceptButton);

        // Agregar el StackPane al VBox
        invitationListVBox.getChildren().add(stackPane);
    }

    private void accept(StackPane stackPane){
        // Lo quita del panel VBox
        invitationListVBox.getChildren().remove(stackPane);
    }

    private void decline(StackPane stackPane){
        // Lo quita del panel VBox
        invitationListVBox.getChildren().remove(stackPane);
    }
}
