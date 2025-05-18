package com.gui.control;

import de.jensd.fx.glyphs.fontawesome.FontAwesomeIcon;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;

import java.io.IOException;
import java.sql.SQLException;
import java.util.Objects;
import java.util.Vector;

import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.TextAlignment;
import javafx.stage.Modality;
import javafx.stage.Stage;
import model.*;

public class BasicUserController {
    // Atributos
    @FXML
    private Button btnReport;

    @FXML
    private Button btnDeleteWaterSource;

    @FXML
    private Button btnManageVisitors;

    @FXML
    private Button btnAddVisitor;

    @FXML
    private Button btnAddWaterSource;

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
    private HBox btnsWaterSources;

    @FXML
    private StackPane notifications;

    @FXML
    private StackPane notificationsBell;

    @FXML
    private StackPane profilePane;

    @FXML
    private FontAwesomeIcon configurationPane;

    @FXML
    private Label notificationsNumber;

    private User userFound;

    private Vector<String> visitorsEmails;

    // Métodos
    // Método que se ejecuta al iniciar
    public void initializeManually() {
        // Le agrega al userFound sus OwnedSensorKits
        userFound = ConnectionDB.giveHimHisWaterSources(userFound);

        // Si no hay ningún water source
        if (userFound.getOwnedSensorsKits().isEmpty()) {
            lblHomeWell.setText("No Sensor Kit Added");
            // Desactiva los botones (4): 'Report Malfunction', 'Delete Water Source', 'Manage Visitors', 'Add Visitor'
            btnReport.setDisable(true);
            btnDeleteWaterSource.setDisable(true);
            btnManageVisitors.setDisable(true);
            btnAddVisitor.setDisable(true);
        } else {
            // Botones de Water Sources
            if (!userFound.getOwnedSensorsKits().isEmpty()) {
                for (int i = 0; i < userFound.getOwnedSensorsKits().size(); i++) {
                    // Agrega Botones
                    Button button = new Button(userFound.getOwnedSensorsKits().get(i).getName());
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
                            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/gui/view/basicUser.fxml"));
                            Parent root = loader.load();

                            // Obtiene el controlador de la nueva ventana y le pasa el nombre del usuario
                            BasicUserController controller = loader.getController();
                            controller.setUserFound(userFound);
                            controller.setLblHi(userFound.getName());
                            controller.changeWaterSource(button);

                            // Obtener la ventana actual (Stage)
                            Stage stage = (Stage) btnAddWaterSource.getScene().getWindow();

                            // Start fade-out transition
                            JSonController.createTransition(stage, "AquaCheck - Basic User", root).play();
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    });
                    // Agregar el botón al HBox
                    btnsWaterSources.getChildren().add(button);
                }
            }
            // Carga el nombre del primer water source
            lblHomeWell.setText(userFound.getOwnedSensorsKits().get(0).getName());

            // Inicializa los emails de visitantes
            visitorsEmails = new Vector<>();
            // Añade los visitantes al vector - mira en que Water Source estas
            SensorKit thisSensorKit = null;
            for (int i = 0; i < userFound.getOwnedSensorsKits().size(); i++) {
                if (userFound.getOwnedSensorsKits().get(i).getName().equals(lblHomeWell.getText())) {
                    thisSensorKit = userFound.getOwnedSensorsKits().get(i);
                }
            }
            thisSensorKit = ConnectionDB.giveTheWaterSourceHisVisitorsUsers(thisSensorKit);
            if (!thisSensorKit.getUsersEmailWithVisibleAcces().isEmpty()) {
                visitorsEmails = thisSensorKit.getUsersEmailWithVisibleAcces();
            }

            // Carga los últimos valores del primer water source si es que hay
            if (!userFound.getOwnedSensorsKits().get(0).getSensorsValues().isEmpty()) {
                double[] sensorValues = new double[3];
                sensorValues[0] = userFound.getOwnedSensorsKits().get(0).getSensorsValues().get(userFound.getOwnedSensorsKits().get(0).getSensorsValues().size() - 1).getPhValue();
                sensorValues[1] = userFound.getOwnedSensorsKits().get(0).getSensorsValues().get(userFound.getOwnedSensorsKits().get(0).getSensorsValues().size() - 1).getTurbidityValue();
                sensorValues[2] = userFound.getOwnedSensorsKits().get(0).getSensorsValues().get(userFound.getOwnedSensorsKits().get(0).getSensorsValues().size() - 1).getTDSValue();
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
    }

    @FXML
    public void addWaterSource() {
        // Revisa que tengas menos de 5 water sources, si tienes menos entra en el if
        if (userFound.getOwnedSensorsKits().size() < 5) {
            String wellName = "Error";
            try {
                // Cargar el contenido de la nueva ventana desde el archivo FXML
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/gui/view/addWaterSource.fxml"));
                Parent root = loader.load();

                // Obtener el controlador de la ventana secundaria
                AddWaterSourceController secondaryController = loader.getController();
                secondaryController.setUserFound(userFound);

                // Crear un nuevo Stage (ventana)
                Stage newStage = new Stage();
                newStage.setTitle("AquaCheck - Add Water Source");
                newStage.setScene(new Scene(root));

                // Cargar la imagen del logo y aplicarla a la nueva ventana
                Image logo = new Image(getClass().getResource("/images/Octopus.png").toExternalForm());
                newStage.getIcons().add(logo);

                // Configurar la ventana como modal (bloquea interacción con otras ventanas)
                newStage.initModality(Modality.APPLICATION_MODAL);

                // Mostrar la ventana encima
                newStage.showAndWait(); // Bloquea hasta que se cierre

                // Obtener el valor del TextField de la ventana secundaria
                wellName = secondaryController.getTextFieldValue();
            } catch (Exception e) {
                e.printStackTrace();
            }

            if (!wellName.equals("Error")) {
                try {
                    // Inserta el Water Source a la BD
                    int waterSourceId = ConnectionDB.insertWaterSource(wellName);
                    // Inserta el View a la BD
                    // relationWithWaterSource: '0' you own it, '1' you are invited, '2' you are a visitor
                    ConnectionDB.insertViews(userFound.getId(), waterSourceId, 0);
                } catch (SQLException e) {
                    e.printStackTrace();
                }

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
                    Stage stage = (Stage) btnAddWaterSource.getScene().getWindow();

                    // Start fade-out transition
                    JSonController.createTransition(stage, "AquaCheck - Basic User", root).play();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
        }
    }

    @FXML
    public void addVisitor() {
        String visitorEmail = "Error";
        String visitorName = "Error";
        int idVisitorUser = -1;

        // Mira en que Sensor Kit estas
        SensorKit thisSensorKit = null;
        for (int i = 0; i < userFound.getOwnedSensorsKits().size(); i++) {
            if (userFound.getOwnedSensorsKits().get(i).getName().equals(lblHomeWell.getText())) {
                thisSensorKit = userFound.getOwnedSensorsKits().get(i);
            }
        }

        // Carga la ventana interna - secundaria
        try {
            // Cargar el contenido de la nueva ventana desde el archivo FXML
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/gui/view/addVisitor.fxml"));
            Parent root = loader.load();

            // Obtener el controlador de la ventana secundaria
            AddVisitorController secondaryController = loader.getController();
            secondaryController.setActualSensorKit(thisSensorKit);
            secondaryController.setYourEmail(userFound.getEmail());

            // Crear un nuevo Stage (ventana)
            Stage newStage = new Stage();
            newStage.setTitle("AquaCheck - Add Visitor");
            newStage.setScene(new Scene(root));

            // Cargar la imagen del logo y aplicarla a la nueva ventana
            Image logo = new Image(getClass().getResource("/images/Octopus.png").toExternalForm());
            newStage.getIcons().add(logo);

            // Configurar la ventana como modal (bloquea interacción con otras ventanas)
            newStage.initModality(Modality.APPLICATION_MODAL);

            // Mostrar la ventana encima
            newStage.showAndWait(); // Bloquea hasta que se cierre

            // Obtener el valor del TextField de la ventana secundaria
            visitorEmail = secondaryController.getTextFieldValue();
            visitorName = secondaryController.getVisitorName();
            idVisitorUser = secondaryController.getIdVisitorUser();
        } catch (Exception e) {
            e.printStackTrace();
        }

        if (!visitorEmail.equals("Error")) {
            // Inserta el View a la BD
            // relationWithWaterSource: '0' you own it, '1' you are invited, '2' you are a visitor, '3' invitation rejected
            try {
                ConnectionDB.insertViews(idVisitorUser, thisSensorKit.getId(), 1);
            } catch (SQLException e) {
                e.printStackTrace();
            }

            // Mandarle un correo notificando la invitación al usuario invitado
            JSonController.sendEmail(visitorEmail, userFound.getName() + " has invited you to join his well!", visitorName + ", " + userFound.getName() + " " + userFound.getSurname() + " has invited you to join his " + thisSensorKit.getName() + " well!");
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
                Stage stage = (Stage) btnAddWaterSource.getScene().getWindow();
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
    public void manageVisitors() {
        // Mira en que Water Source estas
        SensorKit thisWaterSource = null;
        for (int i = 0; i < userFound.getOwnedSensorsKits().size(); i++) {
            if (userFound.getOwnedSensorsKits().get(i).getName().equals(lblHomeWell.getText())) {
                thisWaterSource = userFound.getOwnedSensorsKits().get(i);
            }
        }

        try {
            // Cargar el contenido de la nueva ventana desde el archivo FXML
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/gui/view/manageVisitors.fxml"));
            Parent root = loader.load();

            // Obtener el controlador de la ventana secundaria
            ManageVisitorsController manageVisitorsController = loader.getController();
            manageVisitorsController.addVisitorToVBox(visitorsEmails);
            manageVisitorsController.setSensorKit(thisWaterSource);
            manageVisitorsController.setUserFound(userFound);
            manageVisitorsController.setBasicUserController(this);

            // Crear un nuevo Stage (ventana)
            Stage newStage = new Stage();
            newStage.setTitle("AquaCheck - Manage Visitors");
            newStage.setScene(new Scene(root));

            // Cargar la imagen del logo y aplicarla a la nueva ventana
            Image logo = new Image(getClass().getResource("/images/Octopus.png").toExternalForm());
            newStage.getIcons().add(logo);

            // Configurar la ventana como modal (bloquea interacción con otras ventanas)
            newStage.initModality(Modality.APPLICATION_MODAL);

            // Mostrar la ventana encima
            newStage.showAndWait(); // Bloquea hasta que se cierre

            // Actualiza los emails de visitantes
            visitorsEmails = manageVisitorsController.getWaterSource().getUsersEmailWithVisibleAcces();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    public void changeWaterSource(Button buttonPressed) {
        lblHomeWell.setText(buttonPressed.getText());
        userFound = ConnectionDB.giveHimHisWaterSources(userFound);

        // Busca el index
        int index = 0;
        do {
            if (userFound.getOwnedSensorsKits().get(index).getName().equals(buttonPressed.getText())) {
                break;
            }
            index++;
        } while (index < userFound.getOwnedSensorsKits().size());

        // Botones de Water Sources
        if (!userFound.getOwnedSensorsKits().isEmpty()) {
            for (int i = 0; i < userFound.getOwnedSensorsKits().size(); i++) {
                // Agrega Botones
                Button button = new Button(userFound.getOwnedSensorsKits().get(i).getName());

                // Dar estilo a los botones (Activo - No Activo)
                if (i == index) {
                    button.getStyleClass().add("waterSourceButtonActive");
                } else {
                    button.getStyleClass().add("waterSourceButton");
                }

                button.setOnAction(event -> {
                    // Carga la siguiente ventana
                    try {
                        // Cargar el contenido de la nueva ventana desde el archivo FXML
                        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/gui/view/basicUser.fxml"));
                        Parent root = loader.load();

                        // Obtiene el controlador de la nueva ventana y le pasa el nombre del usuario
                        BasicUserController controller = loader.getController();
                        controller.setUserFound(userFound);
                        controller.setLblHi(userFound.getName());
                        controller.changeWaterSource(button);

                        // Obtener la ventana actual (Stage)
                        Stage stage = (Stage) btnAddWaterSource.getScene().getWindow();

                        // Start fade-out transition
                        JSonController.createTransition(stage, "AquaCheck - Basic User", root).play();
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                });
                // Agregar el botón al HBox
                btnsWaterSources.getChildren().add(button);
            }
        }

        // Inicializa los emails de visitantes
        visitorsEmails = new Vector<>();
        // Añade los visitantes al vector - mira en que Water Source estas
        SensorKit thisSensorKit = null;
        for (int i = 0; i < userFound.getOwnedSensorsKits().size(); i++) {
            if (userFound.getOwnedSensorsKits().get(i).getName().equals(lblHomeWell.getText())) {
                thisSensorKit = userFound.getOwnedSensorsKits().get(i);
            }
        }
        thisSensorKit = ConnectionDB.giveTheWaterSourceHisVisitorsUsers(thisSensorKit);
        if (!thisSensorKit.getUsersEmailWithVisibleAcces().isEmpty()) {
            visitorsEmails = thisSensorKit.getUsersEmailWithVisibleAcces();
        }

        // Carga los valores del water source si es que hay
        if (!userFound.getOwnedSensorsKits().get(index).getSensorsValues().isEmpty()) {
            double[] sensorValues = new double[3];
            sensorValues[0] = userFound.getOwnedSensorsKits().get(index).getSensorsValues().get(userFound.getOwnedSensorsKits().get(index).getSensorsValues().size() - 1).getPhValue();
            sensorValues[1] = userFound.getOwnedSensorsKits().get(index).getSensorsValues().get(userFound.getOwnedSensorsKits().get(index).getSensorsValues().size() - 1).getTurbidityValue();
            sensorValues[2] = userFound.getOwnedSensorsKits().get(index).getSensorsValues().get(userFound.getOwnedSensorsKits().get(index).getSensorsValues().size() - 1).getTDSValue();
            SensorController.initialiceSensors(sensorValues, phArc, turbidityArc, tdsArc, totalResult, finalLetter, phValue, turbidityValue, tdsValue);
        } else {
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
    public void createReport() {
        boolean isCompleted = false;

        // Carga la ventana interna - secundaria
        try {
            // Cargar el contenido de la nueva ventana desde el archivo FXML
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/gui/view/createReport.fxml"));
            Parent root = loader.load();

            // Obtener el controlador de la ventana secundaria
            CreateReportController secondaryController = loader.getController();

            // Crear un nuevo Stage (ventana)
            Stage newStage = new Stage();
            newStage.setTitle("AquaCheck - Create Report");
            newStage.setScene(new Scene(root));

            // Cargar la imagen del logo y aplicarla a la nueva ventana
            Image logo = new Image(getClass().getResource("/images/Octopus.png").toExternalForm());
            newStage.getIcons().add(logo);

            // Configurar la ventana como modal (bloquea interacción con otras ventanas)
            newStage.initModality(Modality.APPLICATION_MODAL);

            // Mostrar la ventana encima
            newStage.showAndWait(); // Bloquea hasta que se cierre

            // Obtener el valor del TextField de la ventana secundaria
            isCompleted = secondaryController.getCompleted();
            if (isCompleted) {
                // Mira en que Water Source estas
                SensorKit thisWaterSource = null;
                for (int i = 0; i < userFound.getOwnedSensorsKits().size(); i++) {
                    if (userFound.getOwnedSensorsKits().get(i).getName().equals(lblHomeWell.getText())) {
                        thisWaterSource = userFound.getOwnedSensorsKits().get(i);
                    }
                }

                // Inserta el Report en el DB
                ConnectionDB.insertReport(thisWaterSource.getId(), secondaryController.getReportName(), secondaryController.getCategory(), "Open", secondaryController.getDepartment(), secondaryController.getNotes());
            }
        } catch (Exception e) {
            e.printStackTrace();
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
        if (clickedBtn){JSonController.openNewWindow("AquaCheck - Log In","/com/gui/view/login.fxml", btnAddWaterSource);}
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
    public void viewWaterSources() {
        // Carga la siguiente ventana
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
            Stage stage = (Stage) btnAddWaterSource.getScene().getWindow();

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
            Stage stage = (Stage) btnAddWaterSource.getScene().getWindow();

            // Start fade-out transition
            JSonController.createTransition(stage, "AquaCheck - Basic User", root).play();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    public void deleteWaterSource() {
        boolean delete;
        try {
            // Cargar el contenido de la nueva ventana desde el archivo FXML
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/gui/view/deleteConfirmation.fxml"));
            Parent root = loader.load();

            // Obtener el controlador de la ventana secundaria
            DeleteConfirmationController secondaryController = loader.getController();
            secondaryController.initializeManually('d');

            // Crear un nuevo Stage (ventana)
            Stage newStage = new Stage();
            newStage.setTitle("AquaCheck - Delete Confirmation");
            newStage.setScene(new Scene(root));

            // Cargar la imagen del logo y aplicarla a la nueva ventana
            Image logo = new Image(getClass().getResource("/images/Octopus.png").toExternalForm());
            newStage.getIcons().add(logo);

            // Configurar la ventana como modal (bloquea interacción con otras ventanas)
            newStage.initModality(Modality.APPLICATION_MODAL);

            // Mostrar la ventana encima
            newStage.showAndWait(); // Bloquea hasta que se cierre

            // Obtener el valor del boolean de la ventana secundaria
            delete = secondaryController.getDelete();
        } catch (Exception e) {
            e.printStackTrace();
            delete = false;
        }

        if (delete) {
            // Borrar de la BD una fila de la tabla Water_source y la view se borra en cascada
            // Bucle para encontrar el ID de la Water Source a eliminar (poner isVisible = 1)
            int i = 0, waterSourceId = -1;
            do {
                if (userFound.getOwnedSensorsKits().get(i).getName().equals(lblHomeWell.getText())) {
                    ConnectionDB.updateWaterSourceIsVisible(userFound.getOwnedSensorsKits().get(i).getId(), 1);
                    waterSourceId = userFound.getOwnedSensorsKits().get(i).getId();
                    break;
                }
                i++;
            } while (i < userFound.getOwnedSensorsKits().size());

            // Cambiar la relación con el water source con cada visitor user en views
            Vector<View> viewsList = ConnectionDB.selectViews();

            for (i = 0; i < viewsList.size(); i++) {
                // Comprueba que los IDs de las Water Sources son iguales PERO que no es el owner del Water Source
                if (viewsList.get(i).getIdWaterSource() == waterSourceId && viewsList.get(i).getIdUser() != userFound.getId()) {
                    try {
                        ConnectionDB.updateRelationWithWaterSource(viewsList.get(i).getIdUser(), waterSourceId, 4);
                    } catch (SQLException e) {
                        e.printStackTrace();
                    }
                }
            }

            // Reinicia la ventana actual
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
                Stage stage = (Stage) btnAddWaterSource.getScene().getWindow();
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
    private void chatMessages() {
        new Thread(() -> {
            try {
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/gui/view/messagesWindow.fxml"));
                Parent root = loader.load();

                // Esto lo hacemos en el hilo de JavaFX
                Platform.runLater(() -> {
                    try {
                        MessagesControler secondaryController = loader.getController();
                        secondaryController.setUserFound(userFound);
                        secondaryController.initializeManually();

                        Stage newStage = new Stage();
                        newStage.setTitle("AquaCheck - Support Chat");
                        newStage.setScene(new Scene(root));

                        Image logo = new Image(getClass().getResource("/images/Octopus.png").toExternalForm());
                        newStage.getIcons().add(logo);

                        newStage.show();
                        // Terminas el hilo del listener al cerrar la ventana
                        newStage.setOnCloseRequest(e -> {
                            secondaryController.stopMessageListener();
                        });

                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                });

            } catch (IOException e) {
                e.printStackTrace();
            }
        }).start();
    }

    @FXML
    private void viewHistoryYesterday() {
        if (!btnsWaterSources.getChildren().isEmpty()) {
            int i = 0;
            do {
                Button button = (Button) btnsWaterSources.getChildren().get(i);
                if (button.getText().equals(lblHomeWell.getText())) {
                    viewHistory("Yesterday", button);
                }
                i++;
            } while (i < btnsWaterSources.getChildren().size());
        }
    }

    @FXML
    private void viewHistory7D() {
        if (!btnsWaterSources.getChildren().isEmpty()) {
            int i = 0;
            do {
                Button button = (Button) btnsWaterSources.getChildren().get(i);
                if (button.getText().equals(lblHomeWell.getText())) {
                    viewHistory("7D", button);
                }
                i++;
            } while (i < btnsWaterSources.getChildren().size());
        }
    }

    @FXML
    private void viewHistory30D() {
        if (!btnsWaterSources.getChildren().isEmpty()) {
            int i = 0;
            do {
                Button button = (Button) btnsWaterSources.getChildren().get(i);
                if (button.getText().equals(lblHomeWell.getText())) {
                    viewHistory("30D", button);
                }
                i++;
            } while (i < btnsWaterSources.getChildren().size());
        }
    }

    @FXML
    private void viewHistory3M() {
        if (!btnsWaterSources.getChildren().isEmpty()) {
            int i = 0;
            do {
                Button button = (Button) btnsWaterSources.getChildren().get(i);
                if (button.getText().equals(lblHomeWell.getText())) {
                    viewHistory("3M", button);
                }
                i++;
            } while (i < btnsWaterSources.getChildren().size());
        }
    }

    @FXML
    private void viewHistory6M() {
        if (!btnsWaterSources.getChildren().isEmpty()) {
            int i = 0;
            do {
                Button button = (Button) btnsWaterSources.getChildren().get(i);
                if (button.getText().equals(lblHomeWell.getText())) {
                    viewHistory("6M", button);
                }
                i++;
            } while (i < btnsWaterSources.getChildren().size());
        }
    }

    @FXML
    private void viewHistory12M() {
        if (!btnsWaterSources.getChildren().isEmpty()) {
            int i = 0;
            do {
                Button button = (Button) btnsWaterSources.getChildren().get(i);
                if (button.getText().equals(lblHomeWell.getText())) {
                    viewHistory("12M", button);
                }
                i++;
            } while (i < btnsWaterSources.getChildren().size());
        }
    }

    // timeInterval: Yesterday, 7D, 30D, 3M, 6M, 12M
    private void viewHistory(String timeInterval, Button btnPressed) {
        try {
            // Cargar el contenido de la nueva ventana desde el archivo FXML
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/gui/view/basicUserHistory.fxml"));
            Parent root = loader.load();

            // Obtiene el controlador de la nueva ventana y le pasa el nombre del usuario
            BasicUserHistoryController secondaryController = loader.getController();
            secondaryController.setTimeInterval(timeInterval);
            secondaryController.setUserFound(userFound);
            secondaryController.changeWaterSource(btnPressed);
            secondaryController.changeColorTimeInterval();

            // Obtener la ventana actual (Stage)
            Stage stage = (Stage) btnAddWaterSource.getScene().getWindow();
            // Le da un stylesheet a la escena
            stage.getScene().getStylesheets().add(getClass().getResource("/css/basicUserStyle.css").toExternalForm());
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