package com.gui.control;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;

import java.util.Objects;
import java.util.Vector;

import javafx.scene.layout.VBox;
import javafx.scene.text.Font;
import javafx.scene.text.TextAlignment;
import javafx.stage.Modality;
import javafx.stage.Stage;
import model.SensorKit;
import model.SensorsValues;
import model.User;

public class BasicUserController {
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
    private Button btnAddWaterSource;

    @FXML
    private Button btnAddVisitor;

    @FXML
    private HBox btnsWaterSources;

    private User userFound;     // Se le asigna en el hiJohn

    // Métodos
    // Método que se ejecuta al iniciar
    @FXML
    public void initializeManually() {
        // Si no hay ningún water source
        if (userFound.getSensorsKits().isEmpty()) {
            lblHomeWell.setText("No Sensor Kit Added");
        }
        else {
            // Botones de Water Sources
            if (userFound.getSensorsKits().size() > 0) {
                for (int i = 0; i < userFound.getSensorsKits().size(); i++) {
                    // Agrega Botones
                    Button button = new Button(userFound.getSensorsKits().get(i).getName());
                    // Dar estilo a los botones (Activo - No Activo)
                    if (i == 0){button.getStyleClass().add("waterSourceButtonActive");}
                    else {button.getStyleClass().add("waterSourceButton");}

                    button.setOnAction(event -> {
                        // Carga la siguiente ventana
                        try {
                            // Cargar el contenido de la nueva ventana desde el archivo FXML
                            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/gui/view/basicUser.fxml"));
                            Parent root = loader.load();

                            // Obtiene el controlador de la nueva ventana y le pasa el nombre del usuario
                            BasicUserController controller = loader.getController();
                            controller.setEmail(email);
                            controller.hiJohn();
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
            lblHomeWell.setText(userFound.getSensorsKits().get(0).getName());
            // Carga los valores del primer water source si es que hay
            if (!userFound.getSensorsKits().get(0).getSensorsValues().isEmpty()) {
                double[] sensorValues = new double[3];
                sensorValues[0] = userFound.getSensorsKits().get(0).getSensorsValues().get(userFound.getSensorsKits().get(0).getSensorsValues().size() - 1).getPhValue();
                sensorValues[1] = userFound.getSensorsKits().get(0).getSensorsValues().get(userFound.getSensorsKits().get(0).getSensorsValues().size() - 1).getTurbidityValue();
                sensorValues[2] = userFound.getSensorsKits().get(0).getSensorsValues().get(userFound.getSensorsKits().get(0).getSensorsValues().size() - 1).getTDLValue();
                SensorController.initialiceSensors(sensorValues, phArc, turbidityArc, tdlArc, totalResult, finalLetter, phValue, turbidityValue, tdlValue);
            }
            else {
                // No hay valores en el primer sensor kit
                SensorController.noValues(phValue, turbidityValue, tdlValue);
            }
        }
    }

    @FXML
    public void addWaterSource(){
        // Revisa que tengas menos de 5 water sources, si tienes menos entra en el if
        if (userFound.getSensorsKits().size() < 5) {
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
                newStage.setTitle("AquaCheck - Add Visitor");
                newStage.setScene(new Scene(root));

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
                int idAUsar = -1;
                boolean idUsable;
                // Mirada que id le corresponde
                // Revisa si es que hay 0 sensor kits
                if (userFound.getSensorsKits().isEmpty()){idAUsar = 1;}
                else {
                    for (int i = 1; i <= (userFound.getSensorsKits().size() + 1); i++) {
                        idUsable = true;
                        for (int j = 0; j < userFound.getSensorsKits().size(); j++) {
                            // Dividir el id usando el guion (los id's son como: 120-1)[IdUsuario - IdSensorKit]
                            String[] parts = userFound.getSensorsKits().get(j).getId().split("-");
                            if (Integer.parseInt(parts[1]) == i) {
                                idUsable = false;
                                break;
                            }
                        }
                        if (idUsable) {
                            idAUsar = i;
                            break;
                        }
                    }
                }

                String idSensorKit = userFound.getId() + "-" + idAUsar;

                // Modifica en usersList nuestro usuario con su sensorKitList
                Vector<User> usersList = JSonController.returnVectorFromJsonAArray();
                // Encuentra el usuario
                for (int i = 0; i < usersList.size(); i++) {
                    if (usersList.get(i).getEmail().equals(userFound.getEmail())) {
                        usersList.get(i).getSensorsKits().add(new SensorKit(idSensorKit, wellName, true));
                        JSonController.vectorToJson(usersList);
                    }
                }

                // Carga la siguiente ventana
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
                    Stage stage = (Stage) btnAddWaterSource.getScene().getWindow();

                    // Start fade-out transition
                    JSonController.createTransition(stage, "AquaCheck - Basic User", root).play();
                } catch (Exception e) {
                    e.printStackTrace();
                }
            }
            // Si es que cerro la ventana
            else {

            }
        }
    }

    @FXML
    public void addVisitor() {
        try {
            // Cargar el contenido de la nueva ventana desde el archivo FXML
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/gui/view/addVisitor.fxml"));
            Parent root = loader.load();

            // Crear un nuevo Stage (ventana)
            Stage newStage = new Stage();
            newStage.setTitle("AquaCheck - Add Visitor");
            newStage.setScene(new Scene(root));

            // Configurar la ventana como modal (bloquea interacción con otras ventanas)
            newStage.initModality(Modality.APPLICATION_MODAL);

            // Mostrar la ventana encima
            newStage.showAndWait(); // Bloquea hasta que se cierre
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
    @FXML
    public void changeWaterSource(Button buttonPressed){
        lblHomeWell.setText(buttonPressed.getText());

        // Busca el index
        int index = 0;
        do {
            if (userFound.getSensorsKits().get(index).getName().equals(buttonPressed.getText())){
                break;
            }
            index++;
        } while (index < userFound.getSensorsKits().size());

        // Botones de Water Sources
        if (userFound.getSensorsKits().size() > 0) {
            for (int i = 0; i < userFound.getSensorsKits().size(); i++) {
                // Agrega Botones
                Button button = new Button(userFound.getSensorsKits().get(i).getName());

                // Dar estilo a los botones (Activo - No Activo)
                if (i == index){button.getStyleClass().add("waterSourceButtonActive");}
                else {button.getStyleClass().add("waterSourceButton");}

                button.setOnAction(event -> {
                    // Carga la siguiente ventana
                    try {
                        // Cargar el contenido de la nueva ventana desde el archivo FXML
                        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/gui/view/basicUser.fxml"));
                        Parent root = loader.load();

                        // Obtiene el controlador de la nueva ventana y le pasa el nombre del usuario
                        BasicUserController controller = loader.getController();
                        controller.setEmail(email);
                        controller.hiJohn();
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

        // Carga los valores del water source si es que hay
        if (!userFound.getSensorsKits().get(index).getSensorsValues().isEmpty()) {
            double[] sensorValues = new double[3];
            sensorValues[0] = userFound.getSensorsKits().get(index).getSensorsValues().get(userFound.getSensorsKits().get(index).getSensorsValues().size() - 1).getPhValue();
            sensorValues[1] = userFound.getSensorsKits().get(index).getSensorsValues().get(userFound.getSensorsKits().get(index).getSensorsValues().size() - 1).getTurbidityValue();
            sensorValues[2] = userFound.getSensorsKits().get(index).getSensorsValues().get(userFound.getSensorsKits().get(index).getSensorsValues().size() - 1).getTDLValue();
            SensorController.initialiceSensors(sensorValues, phArc, turbidityArc, tdlArc, totalResult, finalLetter, phValue, turbidityValue, tdlValue);
        }
        else {
            // No hay valores en el primer sensor kit
            SensorController.noValues(phValue, turbidityValue, tdlValue);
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