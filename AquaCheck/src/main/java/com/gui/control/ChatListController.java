package com.gui.control;

import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import model.Chat;
import model.User;

import java.io.IOException;
import java.sql.Timestamp;
import java.text.SimpleDateFormat;
import java.util.HashMap;
import java.util.Map;
import java.util.Vector;

public class ChatListController {
    // Atributos
    private User userFound;

    @FXML
    private VBox chatListVBox;

    // Métodos
    public void initializeManually() {
        Vector<Chat> chats = ConnectionDB.selectChatForTechs(userFound.getId());
        Vector<User> usersList = ConnectionDB.selectUsers();

        // Crear un Map para búsqueda rápida de usuarios por ID
        Map<Integer, User> usersMap = new HashMap<>();
        for (User user : usersList) {
            usersMap.put(user.getId(), user);
        }

        for (int i = 0; i < chats.size(); i++) {
            // Mira que ID es el que tiene que buscar el nombre y apellido
            int idBasicUser = chats.get(i).getIdSender();
            if (chats.get(i).getIdSender() == userFound.getId()) {idBasicUser = chats.get(i).getIdReceiver();}

            // Buscar usuario en el map
            User contactUser = usersMap.get(idBasicUser);

            String nameAndLastname = "";
            if (contactUser != null) {
                nameAndLastname = contactUser.getName() + " " + contactUser.getSurname();
            }

            // Mira si el último mensaje es tuyo o no para ponerle por delante un 'You:'
            // Además mira si debe poner el círuclo de notificación de no has leido el último mensaje
            if (chats.get(i).getIdSender() != userFound.getId()) {
                drawChatList(nameAndLastname, chats.get(i).getMsg(), chats.get(i).getTimestamp(), false, chats.get(i).getIdSender());
            }
            else {
                drawChatList(nameAndLastname, "You: " + chats.get(i).getMsg(), chats.get(i).getTimestamp(), true, chats.get(i).getIdReceiver());
            }
        }
    }

    public void drawChatList(String name, String lastMsg, Timestamp timestamp, boolean isMessageRead, int basicUserID) {
        // Crear el HBox principal
        HBox chatEntry = new HBox(10); // spacing = 10
        chatEntry.setAlignment(Pos.CENTER_LEFT);
        chatEntry.getStyleClass().add("chat-entry");

        // Agregar el event handler para el click
        chatEntry.setOnMouseClicked(event -> {
            openSupportMessage(name, basicUserID);
        });

        // VBox para el nombre y el mensaje
        VBox messageBox = new VBox(4); // spacing = 4
        HBox.setHgrow(messageBox, Priority.ALWAYS);

        // Label del nombre
        Label nameLabel = new Label(name);
        nameLabel.getStyleClass().add("chat-name");

        // Label del mensaje
        Label messageLabel = new Label(lastMsg);
        messageLabel.getStyleClass().add("chat-message");
        messageLabel.setWrapText(true);

        // Añadir labels al messageBox
        messageBox.getChildren().addAll(nameLabel, messageLabel);

        // VBox para la hora
        VBox timeBox = new VBox(4);
        timeBox.setAlignment(Pos.TOP_RIGHT);

        // Formatear el Timestamp a solo hora y minuto
        SimpleDateFormat sdf = new SimpleDateFormat("HH:mm");
        // Crea el Label timestamp
        Label timeLabel = new Label(sdf.format(timestamp));
        timeLabel.getStyleClass().add("chat-time");

        if (!isMessageRead) {
            // StackPane con indicador de mensajes no leídos
            StackPane unreadIndicator = new StackPane();
            unreadIndicator.getStyleClass().add("unread-indicator");

            // Añadir la hora y el indicador de no leídos al VBox timeBox
            timeBox.getChildren().addAll(timeLabel, unreadIndicator);
        }
        else {
            timeBox.getChildren().addAll(timeLabel);
        }

        //Label unreadCount = new Label("2");
        //unreadCount.getStyleClass().add("unread-count");
        //unreadIndicator.getChildren().add(unreadCount);

        // Añadir los VBoxes al HBox principal
        chatEntry.getChildren().addAll(messageBox, timeBox);

        // Añadimos el HBox al VBox principal
        chatListVBox.getChildren().add(chatEntry);
    }

    private void openSupportMessage(String name, int basicUserID) {
        new Thread(() -> {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/gui/view/messagesWindow.fxml"));
                Parent root = loader.load();

                Platform.runLater(() -> {
                    try {
                        // Obtener el controlador de la ventana secundaria
                        MessagesControler secondaryController = loader.getController();
                        secondaryController.setBasicUserID(basicUserID);
                        secondaryController.setUserFound(userFound);
                        secondaryController.initializeManuallyForTechnician(name);

                        // Crear un nuevo Stage (ventana)
                        Stage newStage = new Stage();
                        newStage.setTitle("AquaCheck - " + name);
                        newStage.setScene(new Scene(root));

                        // Cargar la imagen del logo y aplicarla a la nueva ventana
                        Image logo = new Image(getClass().getResource("/images/Octopus.png").toExternalForm());
                        newStage.getIcons().add(logo);

                        // Mostrar la nueva ventana
                        newStage.show();

                        // Termina el listener cuando se cierre la ventana
                        newStage.setOnCloseRequest(e -> {
                            secondaryController.stopMessageListener();
                        });

                        // Cerrar la ventana actual
                        Stage currentStage = (Stage) chatListVBox.getScene().getWindow();
                        currentStage.close();

                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                });

            } catch (IOException e) {
                e.printStackTrace();
            }
        }).start();
    }


    // Getters & Setters
    public void setUserFound(User userFound) {this.userFound = userFound;}
}