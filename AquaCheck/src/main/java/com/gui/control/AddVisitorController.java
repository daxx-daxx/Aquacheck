package com.gui.control;

import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.stage.Stage;
import model.SensorKit;
import model.User;

import java.util.Vector;

public class AddVisitorController {
    // Atributos
    @FXML
    private Button btnAddVisitor;

    @FXML
    private TextField txtFieldEmail;

    @FXML
    private Label lblVisitorEmailIncorrect;

    private SensorKit waterSource;

    private String visitorEmail = "Error";

    private String visitorName = "Error";

    private int idVisitorUser = -1;

    private String yourEmail;

    // Métodos
    @FXML
    public void addVisitor(){
        // Obtiene el valor del TextField
        boolean emailExists = false;
        visitorEmail = (txtFieldEmail.getText()).trim().toLowerCase();
        User userIvited = null;

        if (!visitorEmail.equals(yourEmail)) {
            // Verifica que existe el email
            Vector<User> usersList = ConnectionDB.selectUsers();
            for (int i = 0; i < usersList.size(); i++) {
                if (usersList.get(i).getEmail().equals(visitorEmail)) {
                    emailExists = true;
                    idVisitorUser = usersList.get(i).getId();
                    visitorName = usersList.get(i).getName();
                    userIvited = usersList.get(i);
                }
            }

            if (emailExists) {
                // Verifica que no este añadido anteriormente
                waterSource = ConnectionDB.giveTheWaterSourceHisVisitorsUsers(waterSource);
                for (int i = 0; i < waterSource.getUsersEmailWithVisibleAcces().size(); i++) {
                    if (visitorEmail.equals(waterSource.getUsersEmailWithVisibleAcces().get(i))) {
                        emailExists = false;
                    }
                }

                if (emailExists) {
                    // Verifica que el usuario no este invitado actualmente
                    userIvited = ConnectionDB.giveHimHisInvitations(userIvited);
                    for (int i = 0; i < userIvited.getPendingInvitations().size(); i++) {
                        if (userIvited.getPendingInvitations().get(i).getWaterSourceId() == waterSource.getId()) {
                            emailExists = false;
                        }
                    }

                    if (emailExists) {
                        // Obtener el Stage actual (ventana)
                        Stage stage = (Stage) btnAddVisitor.getScene().getWindow();
                        // Cerrar la ventana
                        stage.close();
                    } else {
                        lblVisitorEmailIncorrect.setText("User already invited");
                        lblVisitorEmailIncorrect.setVisible(true);
                        visitorEmail = "Error";
                        txtFieldEmail.getStyleClass().add("red-border");
                    }
                } else {
                    lblVisitorEmailIncorrect.setText("User already added");
                    lblVisitorEmailIncorrect.setVisible(true);
                    visitorEmail = "Error";
                    txtFieldEmail.getStyleClass().add("red-border");
                }
            } else {
                lblVisitorEmailIncorrect.setText("No users found with " + visitorEmail + " email");
                lblVisitorEmailIncorrect.setVisible(true);
                visitorEmail = "Error";
                txtFieldEmail.getStyleClass().add("red-border");
            }
        } else {
            lblVisitorEmailIncorrect.setText("You can't invite yourself to your own well");
            lblVisitorEmailIncorrect.setVisible(true);
            visitorEmail = "Error";
            txtFieldEmail.getStyleClass().add("red-border");
        }
    }

    // Método para devolver el valor a la ventana principal
    public String getTextFieldValue() {
        return visitorEmail;
    }

    public String getVisitorName() {return visitorName;}

    public int getIdVisitorUser() {return idVisitorUser;}

    // Getters & Setters
    public void setActualSensorKit(SensorKit actualSensorKit){this.waterSource = actualSensorKit;}

    public void setYourEmail(String newEmail){yourEmail = newEmail;}
}