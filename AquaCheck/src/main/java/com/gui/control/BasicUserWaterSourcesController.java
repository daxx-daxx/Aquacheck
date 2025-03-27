package com.gui.control;

import de.jensd.fx.glyphs.fontawesome.FontAwesomeIcon;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Cursor;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.stage.Modality;
import javafx.stage.Stage;
import model.SensorKit;
import model.User;

import java.sql.SQLException;
import java.util.Vector;

public class BasicUserWaterSourcesController {
    // Atributos
    @FXML
    private Label lblHi;

    @FXML
    private Label lblHomeWell;

    @FXML
    private Label phValue;

    @FXML
    private Label turbidityValue;

    @FXML
    private Label tdsValue;

    @FXML
    private Label finalLetter;

    @FXML
    private StackPane phArc;

    @FXML
    private StackPane turbidityArc;

    @FXML
    private StackPane tdsArc;

    @FXML
    private StackPane totalResult;

    @FXML
    private Button btnLeaveWaterSource;

    @FXML
    private HBox btnsWaterSources;

    @FXML
    private StackPane notifications;

    @FXML
    private StackPane notificationsBell;

    @FXML
    private FontAwesomeIcon configurationPane;

    @FXML
    private StackPane profilePane;

    @FXML
    private Label notificationsNumber;

    private User userFound;     // Se le asigna en el hiJohn

    // Métodos
    // Método que se ejecuta al iniciar
    public void initializeManually() {
        userFound = ConnectionDB.giveHimHisVisibleWaterSources(userFound);

        // Si no hay ningún water source
        if (userFound.getVisibleSensorsKits().isEmpty()) {
            lblHomeWell.setText("No Sensor Kit Added");
        }
        else {
            // Botones de Water Sources
            for (int i = 0; i < userFound.getVisibleSensorsKits().size(); i++) {
                // Agrega Botones
                Button button = new Button(userFound.getVisibleSensorsKits().get(i).getName());
                // Dar estilo a los botones (Activo - No Activo)
                if (i == 0) {
                    button.getStyleClass().add("waterSourceButtonActive");
                } else {
                    button.getStyleClass().add("waterSourceButton");
                }

                button.setOnAction(event -> {
                    // Carga la siguiente ventana
                    try {
                        // Cargar el contenido de la nueva ventana desde el archivo FXML
                        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/gui/view/basicUserWaterSources.fxml"));
                        Parent root = loader.load();

                        // Obtiene el controlador de la nueva ventana y le pasa el nombre del usuario
                        BasicUserWaterSourcesController controller = loader.getController();
                        controller.setUserFound(userFound);
                        controller.setLblHi(userFound.getName());
                        controller.changeWaterSource(button);

                        // Obtener la ventana actual (Stage)
                        Stage stage = (Stage) btnLeaveWaterSource.getScene().getWindow();

                        // Start fade-out transition
                        JSonController.createTransition(stage, "AquaCheck - Basic User", root).play();
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                });
                // Agregar el botón al HBox
                btnsWaterSources.getChildren().add(button);
            }
            // Carga el nombre del primer water source
            lblHomeWell.setText(userFound.getVisibleSensorsKits().get(0).getName());

            // Carga los valores del primer water source si es que hay
            if (!userFound.getVisibleSensorsKits().get(0).getSensorsValues().isEmpty()) {
                double[] sensorValues = new double[3];
                sensorValues[0] = userFound.getVisibleSensorsKits().get(0).getSensorsValues().get(userFound.getVisibleSensorsKits().get(0).getSensorsValues().size() - 1).getPhValue();
                sensorValues[1] = userFound.getVisibleSensorsKits().get(0).getSensorsValues().get(userFound.getVisibleSensorsKits().get(0).getSensorsValues().size() - 1).getTurbidityValue();
                sensorValues[2] = userFound.getVisibleSensorsKits().get(0).getSensorsValues().get(userFound.getVisibleSensorsKits().get(0).getSensorsValues().size() - 1).getTDSValue();
                SensorController.initialiceSensors(sensorValues, phArc, turbidityArc, tdsArc, totalResult, finalLetter, phValue, turbidityValue, tdsValue);
            } else {
                // No hay valores en el primer sensor kit
                SensorController.noValues(phValue, turbidityValue, tdsValue, finalLetter);
            }
        }
        // Carga el número de notificaciones
        userFound = ConnectionDB.giveHimHisInvitations(userFound);
        if (!userFound.getPendingInvitations().isEmpty()) {
            notifications.setVisible(true);
            // Mira si tiene menos de 10 notificaciones
            if (userFound.getPendingInvitations().size() < 10) {
                notificationsNumber.setText(Integer.toString(userFound.getPendingInvitations().size()));
            } else {
                notificationsNumber.setText("9+");
            }
        } else {
            notifications.setVisible(false);
        }
    }

    public void initialize() {
        // Cambia el cursor a la mano cuando estas encima de los iconos
        notificationsBell.setOnMouseEntered(event -> notificationsBell.setCursor(Cursor.HAND));
        configurationPane.setOnMouseEntered(event -> configurationPane.setCursor(Cursor.HAND));
        profilePane.setOnMouseEntered(event -> profilePane.setCursor(Cursor.HAND));
        //configurationPane.setOnMouseExited(event -> configurationPane.setCursor(Cursor.DEFAULT));
    }

    @FXML
    public void changeWaterSource(Button buttonPressed) {
        userFound = ConnectionDB.giveHimHisVisibleWaterSources(userFound);

        lblHomeWell.setText(buttonPressed.getText());

        // Busca el index
        int index = 0;
        do {
            if (userFound.getVisibleSensorsKits().get(index).getName().equals(buttonPressed.getText())){
                break;
            }
            index++;
        } while (index < userFound.getVisibleSensorsKits().size());

        // Botones de Water Sources
        for (int i = 0; i < userFound.getVisibleSensorsKits().size(); i++) {
            // Agrega Botones
            Button button = new Button(userFound.getVisibleSensorsKits().get(i).getName());

            // Dar estilo a los botones (Activo - No Activo)
            if (i == index) {button.getStyleClass().add("waterSourceButtonActive");}
            else {button.getStyleClass().add("waterSourceButton");}

            button.setOnAction(event -> {
                // Carga la siguiente ventana
                try {
                    // Cargar el contenido de la nueva ventana desde el archivo FXML
                    FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/gui/view/basicUserWaterSources.fxml"));
                    Parent root = loader.load();

                    // Obtiene el controlador de la nueva ventana y le pasa el nombre del usuario
                    BasicUserWaterSourcesController controller = loader.getController();
                    controller.setUserFound(userFound);
                    controller.setLblHi(userFound.getName());
                    controller.changeWaterSource(button);

                    // Obtener la ventana actual (Stage)
                    Stage stage = (Stage) btnLeaveWaterSource.getScene().getWindow();

                    // Start fade-out transition
                    JSonController.createTransition(stage, "AquaCheck - Basic User", root).play();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            });
            // Agregar el botón al HBox
            btnsWaterSources.getChildren().add(button);
        }

        // Carga los valores del water source si es que hay
        if (!userFound.getVisibleSensorsKits().get(index).getSensorsValues().isEmpty()) {
            double[] sensorValues = new double[3];
            sensorValues[0] = userFound.getVisibleSensorsKits().get(index).getSensorsValues().get(userFound.getVisibleSensorsKits().get(index).getSensorsValues().size() - 1).getPhValue();
            sensorValues[1] = userFound.getVisibleSensorsKits().get(index).getSensorsValues().get(userFound.getVisibleSensorsKits().get(index).getSensorsValues().size() - 1).getTurbidityValue();
            sensorValues[2] = userFound.getVisibleSensorsKits().get(index).getSensorsValues().get(userFound.getVisibleSensorsKits().get(index).getSensorsValues().size() - 1).getTDSValue();
            SensorController.initialiceSensors(sensorValues, phArc, turbidityArc, tdsArc, totalResult, finalLetter, phValue, turbidityValue, tdsValue);
        }
        else {
            // No hay valores en el primer sensor kit
            SensorController.noValues(phValue, turbidityValue, tdsValue, finalLetter);
        }

        // Carga el número de notificaciones
        if (!userFound.getPendingInvitations().isEmpty()) {
            notifications.setVisible(true);
            // Mira si tiene menos de 10 notificaciones
            if (userFound.getPendingInvitations().size() < 10) {
                notificationsNumber.setText(Integer.toString(userFound.getPendingInvitations().size()));
            } else {
                notificationsNumber.setText("9+");
            }
        } else {
            notifications.setVisible(false);
        }
    }

    @FXML
    public void signOut() {
        boolean clickedBtn = false;
        // Carga la ventana interna - secundaria
        try {
            // Cargar el contenido de la nueva ventana desde el archivo FXML
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/gui/view/signOut.fxml"));
            Parent root = loader.load();

            // Obtener el controlador de la ventana secundaria
            SignOutController secondaryController = loader.getController();
            secondaryController.setUserName(userFound.getName());
            secondaryController.initializeManually();

            // Crear un nuevo Stage (ventana)
            Stage newStage = new Stage();
            newStage.setTitle("AquaCheck - Sign Out");
            newStage.setScene(new Scene(root));

            // Cargar la imagen del logo y aplicarla a la nueva ventana
            Image logo = new Image(getClass().getResource("/images/Octopus.png").toExternalForm());
            newStage.getIcons().add(logo);

            // Configurar la ventana como modal (bloquea interacción con otras ventanas)
            newStage.initModality(Modality.APPLICATION_MODAL);

            // Mostrar la ventana encima
            newStage.showAndWait(); // Bloquea hasta que se cierre

            // Obtener el valor del TextField de la ventana secundaria
            clickedBtn = secondaryController.getClickedBtn();
        } catch (Exception e) {
            e.printStackTrace();
        }
        if (clickedBtn) {JSonController.openNewWindow("AquaCheck - Log In","/com/gui/view/login.fxml", btnLeaveWaterSource);}
    }

    // Leave Water Source como un Visitor User
    @FXML
    public void leaveWaterSource() {
        boolean remove;
        try {
            // Cargar el contenido de la nueva ventana desde el archivo FXML
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/gui/view/deleteConfirmation.fxml"));
            Parent root = loader.load();

            // Obtener el controlador de la ventana secundaria
            DeleteConfirmationController secondaryController = loader.getController();
            secondaryController.initializeManually('r');

            // Crear un nuevo Stage (ventana)
            Stage newStage = new Stage();
            newStage.setTitle("AquaCheck - Remove Confirmation");
            newStage.setScene(new Scene(root));

            // Configurar la ventana como modal (bloquea interacción con otras ventanas)
            newStage.initModality(Modality.APPLICATION_MODAL);

            // Mostrar la ventana encima
            newStage.showAndWait(); // Bloquea hasta que se cierre

            // Obtener el valor del boolean de la ventana secundaria
            remove = secondaryController.getDelete();
        } catch (Exception e) {
            e.printStackTrace();
            remove = false;
        }

        if (remove & !userFound.getVisibleSensorsKits().isEmpty()) {
            // Bucle para cambiar la relación a 4 en views
            int i = 0;
            do {
                if (userFound.getVisibleSensorsKits().get(i).getName().equals(lblHomeWell.getText())) {
                    try {
                        ConnectionDB.updateRelationWithWaterSource(userFound.getId(), userFound.getVisibleSensorsKits().get(i).getId(), 4);
                    } catch (SQLException e) {
                        e.printStackTrace();
                    }
                    break;
                }
                i++;
            } while (i < userFound.getVisibleSensorsKits().size());

            // Reinicia la ventana actual
            try {
                // Cargar el contenido de la nueva ventana desde el archivo FXML
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/gui/view/basicUserWaterSources.fxml"));
                Parent root = loader.load();

                // Obtiene el controlador de la nueva ventana y le pasa el nombre del usuario
                BasicUserWaterSourcesController controller = loader.getController();
                controller.setUserFound(userFound);
                controller.setLblHi(userFound.getName());
                controller.initializeManually();

                // Obtener la ventana actual (Stage)
                Stage stage = (Stage) btnLeaveWaterSource.getScene().getWindow();
                // Le da un stylesheet a la escena
                stage.getScene().getStylesheets().add(getClass().getResource("/css/basicUserStyle.css").toExternalForm());
                // Start fade-out transition
                JSonController.createTransition(stage, "AquaCheck - Basic User", root).play();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    @FXML
    public void notifications() {
        boolean accepted = false;
        try {
            // Cargar el contenido de la nueva ventana desde el archivo FXML
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/gui/view/manageInvites.fxml"));
            Parent root = loader.load();

            // Obtener el controlador de la ventana secundaria
            ManageInvitesController secondaryController = loader.getController();
            secondaryController.setUserFound(userFound);
            secondaryController.addInvitationsToVBox();

            // Crear un nuevo Stage (ventana)
            Stage newStage = new Stage();
            newStage.setTitle("AquaCheck - Notifications");
            newStage.setScene(new Scene(root));

            // Cargar la imagen del logo y aplicarla a la nueva ventana
            Image logo = new Image(getClass().getResource("/images/Octopus.png").toExternalForm());
            newStage.getIcons().add(logo);

            // Configurar la ventana como modal (bloquea interacción con otras ventanas)
            newStage.initModality(Modality.APPLICATION_MODAL);

            // Mostrar la ventana encima
            newStage.showAndWait(); // Bloquea hasta que se cierre

            accepted = secondaryController.getAccepted();
        } catch (Exception e) {
            e.printStackTrace();
        }

        userFound = ConnectionDB.giveHimHisInvitations(userFound);
        // Actualiza el número de notificaciones
        if (!userFound.getPendingInvitations().isEmpty()) {
            notifications.setVisible(true);
            // Mira si tiene menos de 10 notificaciones
            if (userFound.getPendingInvitations().size() < 10) {
                notificationsNumber.setText(Integer.toString(userFound.getPendingInvitations().size()));
            } else {
                notificationsNumber.setText("9+");
            }
        } else {
            notifications.setVisible(false);
        }

        // Mira si es necesario recargar la ventana para actualizar los nuevos sensores
        if (accepted) {
            try {
                // Cargar el contenido de la nueva ventana desde el archivo FXML
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/gui/view/basicUserWaterSources.fxml"));
                Parent root = loader.load();

                // Obtiene el controlador de la nueva ventana y le pasa el nombre del usuario
                BasicUserWaterSourcesController controller = loader.getController();
                controller.setUserFound(userFound);
                controller.setLblHi(userFound.getName());
                controller.initializeManually();

                // Obtener la ventana actual (Stage)
                Stage stage = (Stage) btnLeaveWaterSource.getScene().getWindow();
                // Le da un stylesheet a la escena
                stage.getScene().getStylesheets().add(getClass().getResource("/css/basicUserStyle.css").toExternalForm());
                // Start fade-out transition
                JSonController.createTransition(stage, "AquaCheck - Basic User", root).play();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    @FXML
    public void settings() {
        // Carga la ventana interna - secundaria
        try {
            // Cargar el contenido de la nueva ventana desde el archivo FXML
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/gui/view/editProfile.fxml"));
            Parent root = loader.load();

            // Obtener el controlador de la ventana secundaria
            ProfileSettingsController secondaryController = loader.getController();
            secondaryController.setUserFound(userFound);
            secondaryController.initializeManually();

            // Crear un nuevo Stage (ventana)
            Stage newStage = new Stage();
            newStage.setTitle("AquaCheck - Settings");
            newStage.setScene(new Scene(root));

            // Cargar la imagen del logo y aplicarla a la nueva ventana
            Image logo = new Image(getClass().getResource("/images/Octopus.png").toExternalForm());
            newStage.getIcons().add(logo);

            // Configurar la ventana como modal (bloquea interacción con otras ventanas)
            newStage.initModality(Modality.APPLICATION_MODAL);

            // Mostrar la ventana encima
            newStage.showAndWait(); // Bloquea hasta que se cierre

            // Obtener el valor del TextField de la ventana secundaria
            //clickedBtn = secondaryController.getClickedBtn();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    public void viewMyDashboard() {
        // Carga la siguiente ventana
        try {
            // Cargar el contenido de la nueva ventana desde el archivo FXML
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/gui/view/basicUser.fxml"));
            Parent root = loader.load();

            // Obtiene el controlador de la nueva ventana y le pasa el nombre del usuario
            BasicUserController controller = loader.getController();
            controller.setUserFound(userFound);
            controller.setLblHi(userFound.getName());
            controller.initializeManually();

            // Obtener la ventana actual (Stage)
            Stage stage = (Stage) btnLeaveWaterSource.getScene().getWindow();

            // Start fade-out transition
            JSonController.createTransition(stage, "AquaCheck - Basic User", root).play();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    public void viewMyReports() {
        // Actualiza al usuario con sus reportes
        userFound = ConnectionDB.giveHimHisReports(userFound);

        // Carga la siguiente ventana
        try {
            // Cargar el contenido de la nueva ventana desde el archivo FXML
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/gui/view/basicUserReports.fxml"));
            Parent root = loader.load();

            // Obtiene el controlador de la nueva ventana y le pasa el nombre del usuario
            BasicUserReportsController secondaryController = loader.getController();
            secondaryController.setUserFound(userFound);
            secondaryController.initializeManually();

            // Obtener la ventana actual (Stage)
            Stage stage = (Stage) btnLeaveWaterSource.getScene().getWindow();

            // Start fade-out transition
            JSonController.createTransition(stage, "AquaCheck - Basic User", root).play();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Getters & Setters
    public void setUserFound(User userFound) {this.userFound = userFound;}
    public void setLblHi(String name) {lblHi.setText("Hi, " + name);}
}