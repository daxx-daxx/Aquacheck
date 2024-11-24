package com.gui.control;

import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.text.Font;

import java.util.Vector;

public class ManageVisitorsController {
    // Atributos
    @FXML
    private Button btnAddVisitor;

    @FXML
    private VBox visitorListVBox;

    // Métodos
    public void addVisitorToVBox(Vector<String> emails){
        if (emails != null) {
            for (int i = 0; i < emails.size(); i++) {
                StackPane stackPane = new StackPane();
                stackPane.setPrefHeight(30);

                // Crear el Label
                Label label = new Label(emails.get(i));
                label.setFont(new Font(18));
                StackPane.setAlignment(label, Pos.CENTER_LEFT);

                // Crear el Button
                Button removeButton = new Button("Remove");
                // Configurar fx:id
                removeButton.setId("removeButton" + emails.get(i));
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

    @FXML
    public void addVisitorPressed(){

    }
}
