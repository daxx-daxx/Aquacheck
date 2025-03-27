package com.gui.control;

import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextArea;
import javafx.scene.layout.VBox;
import model.User;

import java.sql.Timestamp;
import java.text.SimpleDateFormat;

public class MessagesControler {
    // Atributos
    private User userFound;

    @FXML
    private TextArea txtAreaMessage;

    @FXML
    private VBox vBoxMessages;

    @FXML
    private ScrollPane scrollPaneMessages;

    // Métodos
    @FXML
    private void sendMessage() {
        String msg = txtAreaMessage.getText().trim();

        if (!msg.isEmpty()) {
            // Introducir el mensaje a la BD como chat
            Timestamp time = ConnectionDB.insertChat(userFound.getId(), 10, msg);
            // Borrar el Text Area
            txtAreaMessage.setText("");

            // Crear el VBox
            VBox messageContainer = new VBox();
            messageContainer.setAlignment(Pos.TOP_RIGHT);

            // Crear el Label msg
            Label messageLabel = new Label(msg);
            messageLabel.getStyleClass().add("message-sent");
            messageLabel.setWrapText(true);
            // Agregar hoja de estilos
            messageLabel.getStylesheets().add(getClass().getResource("/css/messages.css").toExternalForm());

            // Formatear el Timestamp a solo hora y minuto
            SimpleDateFormat sdf = new SimpleDateFormat("HH:mm");
            // Crea el Label timestamp
            Label timestampLabel = new Label(sdf.format(time));
            timestampLabel.getStyleClass().add("timestamp");
            timestampLabel.setWrapText(true);

            // Cargar la hoja de estilos
            String cssPath = getClass().getResource("/css/messages.css").toExternalForm();
            timestampLabel.getStylesheets().add(cssPath);

            // Agregar los Labels al VBox
            messageContainer.getChildren().addAll(messageLabel, timestampLabel);
            // Agregar el VBox principal
            vBoxMessages.getChildren().add(messageContainer);
        }
    }

    // Getters & Setters
    public void setUserFound(User userFound) {this.userFound = userFound;}
}