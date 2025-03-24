package com.gui.control;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.stage.Stage;
import model.User;

import java.sql.SQLException;
import java.util.Vector;

public class KitQuestionController {
    // Atributos
    private String name;

    private String email;

    @FXML
    private Label lblQuestion;

    @FXML
    private Button btnSi;

    // Métodos
    // Método que se ejecuta al iniciar encargado de escribir el nombre más la pregunta en el label
    @FXML
    public void setTextLabel() {
        lblQuestion.setText(name + ", do you have the sensor kit?");
    }

    // Método al presionar el botón 'Sí', lo convierte a Basic User
    @FXML
    public void siButtonPressed(){
        // Actualiza tu role de visitorUser a basicUser
        Vector<User> usersList = ConnectionDB.selectUsers();
        // Verifica que el email existe
        for (int i = 0; i < usersList.size(); i++){
            if (usersList.get(i).getEmail().equals(email)){
                //usersList.get(i).setRole("basicUser");
                //JSonController.vectorToJson(usersList);
                try {
                    ConnectionDB.updateRole(usersList.get(i).getId(), "basicUser");
                } catch (SQLException e) {
                    e.printStackTrace();
                }
            }
        }

        try {
            // Cargar el contenido de la nueva ventana desde el archivo FXML
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/gui/view/basicUser.fxml"));
            Parent root = loader.load();

            // Obtiene el controlador de la nueva ventana y le pasa el nombre del usuario
            BasicUserController controller = loader.getController();
            controller.setEmail(email);
            controller.hiJohn();
            controller.initializeManually();

            // Obtener la ventana actual (Stage)
            Stage stage = (Stage) btnSi.getScene().getWindow();
            // Le da un stylesheet a la escena
            stage.getScene().getStylesheets().add(getClass().getResource("/css/basicUserStyle.css").toExternalForm());

            // Start fade-out transition
            JSonController.createTransition(stage, "AquaCheck - Basic User", root).play();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Método al presionar el botón 'No'
    @FXML
    public void noButtonPressed(){
        // Mantiene tu role de visitorUser
        try {
            // Cargar el contenido de la nueva ventana desde el archivo FXML
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/gui/view/visitorUser.fxml"));
            Parent root = loader.load();

            // Obtiene el controlador de la nueva ventana y le pasa el nombre del usuario
            VisitorUserController controller = loader.getController();
            controller.setEmail(email);
            controller.hiJohn();
            controller.initializeManually();

            // Obtener la ventana actual (Stage)
            Stage stage = (Stage) btnSi.getScene().getWindow();
            // Le da un stylesheet a la escena
            stage.getScene().getStylesheets().add(getClass().getResource("/css/basicUserStyle.css").toExternalForm());

            // Start fade-out transition
            JSonController.createTransition(stage, "AquaCheck - Visitor User", root).play();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Métodos Getters & Setters
    public void setName(String newName){name = newName;}
    public void setEmail(String newEmail){email = newEmail;}
}
