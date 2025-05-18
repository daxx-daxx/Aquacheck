package com.gui.control;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextArea;
import javafx.scene.layout.VBox;
import model.Chat;
import model.User;

import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.Vector;

public class MessagesControler {
    // Atributos
    private User userFound;

    @FXML
    private Label lblMainTitle;

    @FXML
    private TextArea txtAreaMessage;

    @FXML
    private VBox vBoxMessages;

    @FXML
    private ScrollPane scrollPaneMessages;

    // Cambia el método a ejecutar cuando le des a enviar mensaje
    private boolean openByTechnician;

    private int basicUserID;

    private volatile boolean running = true;
    private Thread messageListenerThread;
    private Timestamp lastCheckedTime = new Timestamp(System.currentTimeMillis());


    // Métodos
    public void initializeManually() {
        openByTechnician = false;
        Vector<Chat> chats = ConnectionDB.selectChats(userFound.getId());

        // Depende si es la primera vez que conversas o no, el tiempo del primer mensaje que te envían variará
        if (chats.isEmpty()) {
            Timestamp timestamp = new Timestamp(System.currentTimeMillis());
            drawReceivingMessage("Hey " + userFound.getName() + ", welcome to our support chat. Let us know how we can assist you today, whether you have a question, need guidance, or are facing an issue, we're here to help!"
                    , timestamp);
        } else {
        drawReceivingMessage("Hey " + userFound.getName() + ", welcome to our support chat. Let us know how we can assist you today, whether you have a question, need guidance, or are facing an issue, we're here to help!"
                , chats.get(0).getTimestamp());
        }

        // Introducimos todos los mensajes (enviados y recibidos) al VBox
        for (int i = 0; i < chats.size(); i++) {
            // si lo has enviado tú
            if (chats.get(i).getIdSender() == userFound.getId()) {drawSendingMessage(chats.get(i).getMsg(), chats.get(i).getTimestamp());}
            // si te lo enviaron a ti
            else {drawReceivingMessage(chats.get(i).getMsg(), chats.get(i).getTimestamp());}
        }

        Platform.runLater(() -> scrollPaneMessages.setVvalue(1.0));

        startMessageListener();
    }

    private void drawSendingMessage(String msg, Timestamp timestamp) {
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
        Label timestampLabel = new Label(sdf.format(timestamp));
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

    private void drawReceivingMessage(String msg, Timestamp timestamp) {
        // Crear el VBox
        VBox messageContainer = new VBox();
        messageContainer.setAlignment(Pos.TOP_LEFT);

        // Crear el Label msg
        Label messageLabel = new Label(msg);
        messageLabel.getStyleClass().add("message-received");
        messageLabel.setWrapText(true);
        // Agregar hoja de estilos
        messageLabel.getStylesheets().add(getClass().getResource("/css/messages.css").toExternalForm());

        // Formatear el Timestamp a solo hora y minuto
        SimpleDateFormat sdf = new SimpleDateFormat("HH:mm");
        // Crea el Label timestamp
        Label timestampLabel = new Label(sdf.format(timestamp));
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

    private void startMessageListener() {
        messageListenerThread = new Thread(() -> {
            while (running) {
                try {
                    // Esperar un poco antes de volver a consultar
                    Thread.sleep(2000);

                    // Consultar nuevos mensajes con timestamp mayor al último
                    Vector<Chat> newMessages = ConnectionDB.selectNewMessages(userFound.getId(), lastCheckedTime);

                    if (!newMessages.isEmpty()) {
                        lastCheckedTime = newMessages.lastElement().getTimestamp(); // Actualizar último tiempo
                        Platform.runLater(() -> {
                            for (Chat msg : newMessages) {
                                if (msg.getIdSender() == userFound.getId()) {
                                    drawSendingMessage(msg.getMsg(), msg.getTimestamp());
                                } else {
                                    drawReceivingMessage(msg.getMsg(), msg.getTimestamp());
                                }
                            }
                        });
                    }

                } catch (InterruptedException e) {
                    break;
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        });
        messageListenerThread.setDaemon(true);
        messageListenerThread.start();
    }

    public void stopMessageListener() {
        running = false;
        if (messageListenerThread != null && messageListenerThread.isAlive()) {
            messageListenerThread.interrupt();
        }
    }

    @FXML
    private void sendMessage() {
        if (openByTechnician) {sendMesaggeTechnician();}
        else {sendMesaggeBasicUser();}
        Platform.runLater(() -> scrollPaneMessages.setVvalue(1.0));
    }

    private void sendMesaggeBasicUser() {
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

    private void sendMesaggeTechnician() {
        String msg = txtAreaMessage.getText().trim();

        if (!msg.isEmpty()) {
            // Introducir el mensaje a la BD como chat
            Timestamp time = ConnectionDB.insertChat(userFound.getId(), basicUserID, msg);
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

    public void initializeManuallyForTechnician(String name) {
        openByTechnician = true;

        // Cambia el título de 'Support Chat'
        lblMainTitle.setText("Support Chat - " + name);

        Vector<Chat> chats = ConnectionDB.selectChats(basicUserID);

        // Introducimos todos los mensajes (enviados y recibidos) al VBox
        for (int i = 0; i < chats.size(); i++) {
            // si lo has enviado tú
            if (chats.get(i).getIdSender() == userFound.getId()) {drawSendingMessage(chats.get(i).getMsg(), chats.get(i).getTimestamp());}
            // si te lo enviaron a ti
            else {drawReceivingMessage(chats.get(i).getMsg(), chats.get(i).getTimestamp());}
        }

        Platform.runLater(() -> scrollPaneMessages.setVvalue(1.0));
    }

    // Getters & Setters
    public void setUserFound(User userFound) {this.userFound = userFound;}
    public void setBasicUserID(int newBasicUserID) {this.basicUserID = newBasicUserID;}
}