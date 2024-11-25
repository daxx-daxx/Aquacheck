package com.gui.control;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.stage.Stage;
import model.SensorKit;
import model.User;

import java.util.Vector;

public class VisitorUserController {
    // Atributos
    private String email;

    @FXML
    private Label lblHi;

    @FXML
    private Label lblHomeWell;

    @FXML
    private Label phValue;

    @FXML
    private Label turbidityValue;

    @FXML
    private Label tdlValue;

    @FXML
    private Label finalLetter;

    @FXML
    private StackPane phArc;

    @FXML
    private StackPane turbidityArc;

    @FXML
    private StackPane tdlArc;

    @FXML
    private StackPane totalResult;

    @FXML
    private Button btnLeaveWaterSource;

    @FXML
    private HBox btnsWaterSources;

    private User userFound;     // Se le asigna en el hiJohn

    // Métodos
    public void initializeManually() {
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
                        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/gui/view/visitorUser.fxml"));
                        Parent root = loader.load();

                        // Obtiene el controlador de la nueva ventana y le pasa el nombre del usuario
                        VisitorUserController controller = loader.getController();
                        controller.setEmail(email);
                        controller.hiJohn();
                        controller.changeWaterSource(button);

                        // Obtener la ventana actual (Stage)
                        Stage stage = (Stage) btnLeaveWaterSource.getScene().getWindow();

                        // Start fade-out transition
                        JSonController.createTransition(stage, "AquaCheck - Visitor User", root).play();
                    } catch (Exception e) {
                        e.printStackTrace();
                    }
                });
                // Agregar el botón al HBox
                btnsWaterSources.getChildren().add(button);
            }
        }
            // Carga el nombre del primer water source
            lblHomeWell.setText(userFound.getVisibleSensorsKits().get(0).getName());

            // Carga los valores del primer water source si es que hay
            if (!userFound.getVisibleSensorsKits().get(0).getSensorsValues().isEmpty()) {
                double[] sensorValues = new double[3];
                sensorValues[0] = userFound.getVisibleSensorsKits().get(0).getSensorsValues().get(userFound.getVisibleSensorsKits().get(0).getSensorsValues().size() - 1).getPhValue();
                sensorValues[1] = userFound.getVisibleSensorsKits().get(0).getSensorsValues().get(userFound.getVisibleSensorsKits().get(0).getSensorsValues().size() - 1).getTurbidityValue();
                sensorValues[2] = userFound.getVisibleSensorsKits().get(0).getSensorsValues().get(userFound.getVisibleSensorsKits().get(0).getSensorsValues().size() - 1).getTDLValue();
                SensorController.initialiceSensors(sensorValues, phArc, turbidityArc, tdlArc, totalResult, finalLetter, phValue, turbidityValue, tdlValue);
            } else {
                // No hay valores en el primer sensor kit
                SensorController.noValues(phValue, turbidityValue, tdlValue, finalLetter);
            }
    }

    @FXML
    public void changeWaterSource(Button buttonPressed){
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
                if (i == index){button.getStyleClass().add("waterSourceButtonActive");}
                else {button.getStyleClass().add("waterSourceButton");}

                button.setOnAction(event -> {
                    // Carga la siguiente ventana
                    try {
                        // Cargar el contenido de la nueva ventana desde el archivo FXML
                        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/gui/view/visitorUser.fxml"));
                        Parent root = loader.load();

                        // Obtiene el controlador de la nueva ventana y le pasa el nombre del usuario
                        VisitorUserController controller = loader.getController();
                        controller.setEmail(email);
                        controller.hiJohn();
                        controller.changeWaterSource(button);

                        // Obtener la ventana actual (Stage)
                        Stage stage = (Stage) btnLeaveWaterSource.getScene().getWindow();

                        // Start fade-out transition
                        JSonController.createTransition(stage, "AquaCheck - Visitor User", root).play();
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
            sensorValues[2] = userFound.getVisibleSensorsKits().get(index).getSensorsValues().get(userFound.getVisibleSensorsKits().get(index).getSensorsValues().size() - 1).getTDLValue();
            SensorController.initialiceSensors(sensorValues, phArc, turbidityArc, tdlArc, totalResult, finalLetter, phValue, turbidityValue, tdlValue);
        }
        else {
            // No hay valores en el primer sensor kit
            SensorController.noValues(phValue, turbidityValue, tdlValue, finalLetter);
        }
    }

    // Método que a base de tu email encuentra tu nombre
    public void hiJohn(){
        Vector<User> usersList = JSonController.returnVectorFromJsonAArray();
        userFound = null;

        // Encuentra el usuario que usa ese email
        for (int i = 0; i < usersList.size(); i++){
            if (usersList.get(i).getEmail().equals(email)){
                userFound = usersList.get(i);
            }
        }

        String name = userFound.getName();
        lblHi.setText("Hi, " + name);
        //lblHomeWell.setText(name + "'s Home Well");
    }

    // Getters & Setters
    public void setEmail(String newEmail){email = newEmail;}
}
