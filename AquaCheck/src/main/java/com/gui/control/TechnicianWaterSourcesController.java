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
import javafx.scene.layout.StackPane;
import javafx.stage.Modality;
import javafx.stage.Stage;
import model.SensorKit;
import model.User;
import model.WaterSource;

import java.util.Vector;

public class TechnicianWaterSourcesController {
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
    private Button btnDeleteWaterSource;

    @FXML
    private StackPane notificationsBell;

    @FXML
    private FontAwesomeIcon configurationPane;

    @FXML
    private StackPane profilePane;

    private User userFound;

    // Métodos
    public void initializeManually(WaterSource waterSource) {
        // Carga el nombre del water source
        lblHomeWell.setText(waterSource.getName());

        // Carga los valores del primer water source si es que hay
        if (!waterSource.getSensorsValues().isEmpty()) {
            double[] sensorValues = new double[3];
            sensorValues[0] = waterSource.getSensorsValues().get(waterSource.getSensorsValues().size() - 1).getPhValue();
            sensorValues[1] = waterSource.getSensorsValues().get(waterSource.getSensorsValues().size() - 1).getTurbidityValue();
            sensorValues[2] = waterSource.getSensorsValues().get(waterSource.getSensorsValues().size() - 1).getTDSValue();
            SensorController.initialiceSensors(sensorValues, phArc, turbidityArc, tdsArc, totalResult, finalLetter, phValue, turbidityValue, tdsValue);
        } else {
            // No hay valores en el primer sensor kit
            SensorController.noValues(phValue, turbidityValue, tdsValue, finalLetter);
        }
    }

    public void initialize() {
        // Cambia el cursor a la mano cuando estas encima de los iconos
        notificationsBell.setOnMouseEntered(event -> notificationsBell.setCursor(Cursor.HAND));
        configurationPane.setOnMouseEntered(event -> configurationPane.setCursor(Cursor.HAND));
        profilePane.setOnMouseEntered(event -> profilePane.setCursor(Cursor.HAND));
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
        if (clickedBtn){JSonController.openNewWindow("AquaCheck - Log In","/com/gui/view/login.fxml", btnDeleteWaterSource);}
    }

    @FXML
    public void viewReports() {
        try {
            // Cargar el contenido de la nueva ventana desde el archivo FXML
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/gui/view/reports.fxml"));
            Parent root = loader.load();

            // Obtener el controlador de la ventana secundaria
            ReportsController secondaryController = loader.getController();
            secondaryController.setUserFound(userFound);

            // Obtener la ventana actual (Stage)
            Stage stage = (Stage) btnDeleteWaterSource.getScene().getWindow();
            // Start fade-out transition
            JSonController.createTransition(stage, "AquaCheck - Technician User", root).play();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Método que a base de userFound encuentra tu nombre
    public void setLblHi(String name){
        lblHi.setText("Hi, " + name);
    }

    // Getters & Setters
    public void setUserFound(User newUserFound) {userFound = newUserFound;}
}