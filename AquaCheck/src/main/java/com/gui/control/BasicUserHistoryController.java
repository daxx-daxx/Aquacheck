package com.gui.control;

import de.jensd.fx.glyphs.fontawesome.FontAwesomeIcon;
import javafx.application.Platform;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Cursor;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;

import java.sql.Timestamp;
import java.util.Calendar;
import java.util.Vector;

import javafx.stage.Modality;
import javafx.stage.Stage;
import model.*;

public class BasicUserHistoryController {
    // Atributos
    private String email;

    @FXML
    private Label lblHi;

    @FXML
    private Label lblHomeWell;

    @FXML
    private Button btnAddWaterSource;

    @FXML
    private HBox btnsWaterSources;

    @FXML
    private StackPane btnsTimeIntervals;

    @FXML
    private StackPane notifications;

    @FXML
    private StackPane notificationsBell;

    @FXML
    StackPane profilePane;

    @FXML
    private FontAwesomeIcon configurationPane;

    @FXML
    private Label notificationsNumber;

    @FXML
    private StackPane phArc;

    @FXML
    private StackPane turbidityArc;

    @FXML
    private StackPane tdlArc;

    @FXML
    private StackPane totalResult;

    @FXML
    private Separator separator1;
    @FXML
    private Separator separator2;
    @FXML
    private Separator separator3;
    @FXML
    private Separator separator4;
    @FXML
    private Separator separator5;
    @FXML
    private Separator separator6;

    private User userFound;         // Se le asigna en el hiJohn

    private Vector<String> visitorsEmails;

    private String timeInterval;    // Yesterday, 7D, 30D 3M 6M 12M

    // Métodos
    // Método que se ejecuta al iniciar
    public void initialize() {
        // Cambia el cursor a la mano cuando estas encima de los iconos
        notificationsBell.setOnMouseEntered(event -> notificationsBell.setCursor(Cursor.HAND));
        configurationPane.setOnMouseEntered(event -> configurationPane.setCursor(Cursor.HAND));
        profilePane.setOnMouseEntered(event -> profilePane.setCursor(Cursor.HAND));
    }

    private LineChart<Number, Number> drawLinealGraph(String whatImDrawing) {
        // Ejes del gráfico
        NumberAxis xAxis = new NumberAxis();
        xAxis.setAutoRanging(true);
        NumberAxis yAxis = null;

        if (whatImDrawing.equals("ph")) {
            yAxis = new NumberAxis(1, 14, 1);       // Rango del 1 a 14 e incremento de 1
            yAxis.setLabel("Ph Values");
        }
        else if (whatImDrawing.equals("turbidity")) {
            yAxis = new NumberAxis(0, 5, 1);
            yAxis.setLabel("Turbidity Values");
        }
        else if (whatImDrawing.equals("tdl")) {
            yAxis = new NumberAxis(0, 1200, 100);
            yAxis.setLabel("TDL Values");
        }
        else {
            yAxis = new NumberAxis(0, 100, 10);
            yAxis.setLabel("Quality Index (%)");
        }

        // Ocultar la línea del eje X y los valores
        xAxis.setTickLabelsVisible(false);      // Ocultar valores del eje X
        xAxis.setTickMarkVisible(false);        // Ocultar las marcas del eje X
        xAxis.setOpacity(0);                    // Hacer el eje X invisible

        // Crear el gráfico
        LineChart<Number, Number> lineChart = new LineChart<>(xAxis, yAxis);
        //lineChart.setTitle("Lineal Graph");

        // Quitar el fondo del gráfico
        lineChart.setStyle("-fx-background-color: transparent;");
        lineChart.lookup(".chart-plot-background").setStyle("-fx-background-color: transparent;");   // Fondo del área de ploteo
        lineChart.setHorizontalGridLinesVisible(false);                                                 // Quitar líneas de cuadrícula horizontal
        lineChart.setVerticalGridLinesVisible(false);                                                   // Quitar líneas de cuadrícula vertical
        lineChart.setHorizontalZeroLineVisible(false);

        // Serie de datos
        XYChart.Series<Number, Number> series = new XYChart.Series<>();
        series.setName("Data");

        // Agregar datos a la serie
        // TipoElemento variable : Colección
        // Encuentra el SensorKit con el que estamos trabajando
        SensorKit thisSensorKit = null;
        for (SensorKit sensorKit : userFound.getOwnedSensorsKits()) {
            if (sensorKit.getName().equals(lblHomeWell.getText())) {
                thisSensorKit = sensorKit;
            }
        }

        Vector<SensorsValues> sensorValues= thisSensorKit.getSensorsValues();
        Calendar calendar = Calendar.getInstance();
        Timestamp intervalStart = null;
        int graphPosition = 0;

        // Mira el tiempo
        if (timeInterval.equals("Yesterday")) {
            // Obtener la fecha de ayer
            calendar.add(Calendar.DAY_OF_YEAR, - 1);  // Retroceder un día
            calendar.set(Calendar.HOUR_OF_DAY, 0);           // Medianoche de ayer
            calendar.set(Calendar.MINUTE, 0);
            calendar.set(Calendar.SECOND, 0);
            calendar.set(Calendar.MILLISECOND, 0);
            intervalStart = new Timestamp(calendar.getTimeInMillis());
        } else if (timeInterval.equals("7D")) {
            calendar.add(Calendar.DAY_OF_YEAR, - 7);
            calendar.set(Calendar.HOUR_OF_DAY, 0);
            calendar.set(Calendar.MINUTE, 0);
            calendar.set(Calendar.SECOND, 0);
            calendar.set(Calendar.MILLISECOND, 0);
            intervalStart = new Timestamp(calendar.getTimeInMillis());
        } else if (timeInterval.equals("30D")) {
            calendar.add(Calendar.DAY_OF_YEAR, - 30);
            calendar.set(Calendar.HOUR_OF_DAY, 0);
            calendar.set(Calendar.MINUTE, 0);
            calendar.set(Calendar.SECOND, 0);
            calendar.set(Calendar.MILLISECOND, 0);
            intervalStart = new Timestamp(calendar.getTimeInMillis());
        } else if (timeInterval.equals("3M")) {
            calendar.add(Calendar.MONTH, - 3);        // Retroceder 3 meses
            calendar.set(Calendar.HOUR_OF_DAY, 0);
            calendar.set(Calendar.MINUTE, 0);
            calendar.set(Calendar.SECOND, 0);
            calendar.set(Calendar.MILLISECOND, 0);
            intervalStart = new Timestamp(calendar.getTimeInMillis());
        } else if (timeInterval.equals("6M")) {
            calendar.add(Calendar.MONTH, - 6);
            calendar.set(Calendar.HOUR_OF_DAY, 0);
            calendar.set(Calendar.MINUTE, 0);
            calendar.set(Calendar.SECOND, 0);
            calendar.set(Calendar.MILLISECOND, 0);
            intervalStart = new Timestamp(calendar.getTimeInMillis());
        } else if (timeInterval.equals("12M")) {
            calendar.add(Calendar.YEAR, - 1);         // Retroceder 1 año
            calendar.set(Calendar.HOUR_OF_DAY, 0);
            calendar.set(Calendar.MINUTE, 0);
            calendar.set(Calendar.SECOND, 0);
            calendar.set(Calendar.MILLISECOND, 0);
            intervalStart = new Timestamp(calendar.getTimeInMillis());
        }

        // =========================== PH =========================================================
        if (whatImDrawing.equals("ph")) {
            for (int i = 0; i < sensorValues.size(); i++) {
                // Revisa si el timestamp es de timeInterval
                if (sensorValues.get(i).getTimestamp().after(intervalStart)) {
                    series.getData().add(new XYChart.Data<>(graphPosition, sensorValues.get(i).getPhValue()));
                    graphPosition++;
                }
            }
        }
        // =========================== TURBIDITY ==================================================
        else if (whatImDrawing.equals("turbidity")) {
            for (int i = 0; i < sensorValues.size(); i++) {
                // Revisa si el timestamp es de timeInterval
                if (sensorValues.get(i).getTimestamp().after(intervalStart)) {
                    series.getData().add(new XYChart.Data<>(graphPosition, sensorValues.get(i).getTurbidityValue()));
                    graphPosition++;
                }
            }
        }
        // =========================== TDL ========================================================
        else if (whatImDrawing.equals("tdl")) {
            for (int i = 0; i < sensorValues.size(); i++) {
                // Revisa si el timestamp es de timeInterval
                if (sensorValues.get(i).getTimestamp().after(intervalStart)) {
                    series.getData().add(new XYChart.Data<>(graphPosition, sensorValues.get(i).getTDLValue()));
                    graphPosition++;
                }
            }
        }
        // =========================== RESULT =====================================================
        else if (whatImDrawing.equals("finalResult")) {
            for (int i = 0; i < sensorValues.size(); i++) {
                // Revisa si el timestamp es de timeInterval
                if (sensorValues.get(i).getTimestamp().after(intervalStart)) {
                    double r = calculateFinalResult(sensorValues.get(i).getPhValue(), sensorValues.get(i).getTurbidityValue(), sensorValues.get(i).getTDLValue());
                    series.getData().add(new XYChart.Data<>(graphPosition, r));
                    graphPosition++;
                }
            }
        }

        // Cambiar el color de la línea
        Platform.runLater(() -> {
            lineChart.lookup(".series0").setStyle("-fx-stroke: gray; -fx-stroke-width: 3px;");
        });

        // Listener para esperar la creación de nodos
        series.getData().forEach(data -> {
            data.nodeProperty().addListener((observable, oldValue, newValue) -> {
                if (newValue != null) {
                    // Oculta el nodo del punto (círculos)
                    newValue.setVisible(false);
                }
            });
        });

        // Agregar la serie al gráfico
        lineChart.getData().add(series);

        return lineChart;
    }

    // Método que nos calcula el resultado final (0-100%) a base de ph, turbidity y tdl
    private static double calculateFinalResult(double ph, double turbidity, double tdl) {
        double percentage = 0;

        // Pesos iniciales
        double phWeight = 0.5;              // 50% por defecto
        double turbidityWeight = 0.25;      // 25% por defecto
        double tdlWeight = 0.25;            // 25% por defecto

        // Aumentar el peso de turbidez o TDL si están en 'riesgo'
        if (turbidity > 2) {                    // Turbidez en riesgo
            turbidityWeight += 0.15;            // Incrementar peso
            phWeight -= 0.1;                    // Reducir peso del pH
            tdlWeight -= 0.05;                  // Reducir peso del TDL
        }
        if (tdl > 400) {                        // TDL en riesgo
            tdlWeight += 0.15;                  // Incrementar peso
            phWeight -= 0.1;                    // Reducir peso del pH
            turbidityWeight -= 0.05;            // Reducir peso de la turbidez
        }

        // Chequea que el ph, turbidez y tdl esten en valores potables o automáticamente obtiene la peor calificación
        if (ph < 5 || ph > 9.5 || turbidity > 3 || tdl > 800){
            percentage = 5;
        } else {
            percentage = (calculatePhArcLength(ph) / 180 * 100 * phWeight) + (calculateTurbidityArcLength(turbidity) / 180 * 100 * turbidityWeight) + (calculateTDLArcLength(tdl) / 180 * 100 * tdlWeight);
        }
        return percentage;
    }

    private static double calculatePhArcLength(double phValue) {
        // Si el pH es 7, el arco es 180 grados
        // A medida que el pH se aleja de 7, el arco disminuye
        double distanceFromIdeal = Math.abs(phValue - 7);  // Distancia al valor ideal de pH (7)
        return Math.max(0, ((7 - distanceFromIdeal) / 7) * 180);  // Max para que si sale valor negativo, tome el 0
    }
    private static double calculateTurbidityArcLength(double turbidityValue) {
        // Mientras menos sea la turbidad, más longitud de arco tendrá
        return ((5 - turbidityValue) / 5) * 180; // 180 grados es el arco máximo
    }

    private static double calculateTDLArcLength(double tdlValue) {
        // Mientras menos sea tdl, más longitud de arco tendrá
        return ((1200 - tdlValue) / 1200) * 180; // 180 grados es el arco máximo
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
                if (userFound.getOwnedSensorsKits().isEmpty()) {
                    idAUsar = 1;
                } else {
                    for (int i = 1; i <= (userFound.getOwnedSensorsKits().size() + 1); i++) {
                        idUsable = true;
                        for (int j = 0; j < userFound.getOwnedSensorsKits().size(); j++) {
                            // Dividir el id usando el guion (los id's son como: 120-1)[IdUsuario - IdSensorKit]
                            String[] parts = userFound.getOwnedSensorsKits().get(j).getId().split("-");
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
                        usersList.get(i).getOwnedSensorsKits().add(new SensorKit(idSensorKit, wellName));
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
        String visitorEmail = "Error";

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
            secondaryController.setYourEmail(email);

            // Crear un nuevo Stage (ventana)
            Stage newStage = new Stage();
            newStage.setTitle("AquaCheck - Add Visitor");
            newStage.setScene(new Scene(root));

            // Configurar la ventana como modal (bloquea interacción con otras ventanas)
            newStage.initModality(Modality.APPLICATION_MODAL);

            // Mostrar la ventana encima
            newStage.showAndWait(); // Bloquea hasta que se cierre

            // Obtener el valor del TextField de la ventana secundaria
            visitorEmail = secondaryController.getTextFieldValue();
        } catch (Exception e) {
            e.printStackTrace();
        }

        if (!visitorEmail.equals("Error")) {
            // Busca el index del usuario del email proporcionado y el index de tu usuario
            Vector<User> usersList = JSonController.returnVectorFromJsonAArray();
            int indexVisitorUser = -1;
            for (int i = 0; i < usersList.size(); i++) {
                if (usersList.get(i).getEmail().equals(visitorEmail)) {
                    indexVisitorUser = i;
                }
            }

            // Agrega la invitación al usuario invitado :D
            usersList.get(indexVisitorUser).getPendingInvitations().add(new Invitation(userFound.getId(), usersList.get(indexVisitorUser).getId(), thisSensorKit.getId()));
            JSonController.vectorToJson(usersList);
            // Mandarle un correo notificando la invitación al usuario invitado
            JSonController.sendEmail(visitorEmail, userFound.getName() + " has invited you to join his well!", usersList.get(indexVisitorUser).getName() + ", " + userFound.getName() + " " + userFound.getSurname() + " has invited you to join his " + thisSensorKit.getName() + " well!");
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

            // Configurar la ventana como modal (bloquea interacción con otras ventanas)
            newStage.initModality(Modality.APPLICATION_MODAL);

            // Mostrar la ventana encima
            newStage.showAndWait(); // Bloquea hasta que se cierre

            accepted = secondaryController.getAccepted();
        } catch (Exception e) {
            e.printStackTrace();
        }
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
                controller.setEmail(email);
                controller.hiJohn();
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
        // Mira en que Sensor Kit estas
        SensorKit thisSensorKit = null;
        for (int i = 0; i < userFound.getOwnedSensorsKits().size(); i++) {
            if (userFound.getOwnedSensorsKits().get(i).getName().equals(lblHomeWell.getText())) {
                thisSensorKit = userFound.getOwnedSensorsKits().get(i);
            }
        }

        try {
            // Cargar el contenido de la nueva ventana desde el archivo FXML
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/gui/view/manageVisitors.fxml"));
            Parent root = loader.load();

            // Obtener el controlador de la ventana secundaria
            ManageVisitorsController manageVisitorsController = loader.getController();
            manageVisitorsController.addVisitorToVBox(visitorsEmails);
            manageVisitorsController.setSensorKit(thisSensorKit);
            manageVisitorsController.setUserFound(userFound);
            manageVisitorsController.setBasicUserHistoryController(this);

            // Crear un nuevo Stage (ventana)
            Stage newStage = new Stage();
            newStage.setTitle("AquaCheck - Manage Visitors");
            newStage.setScene(new Scene(root));

            // Configurar la ventana como modal (bloquea interacción con otras ventanas)
            newStage.initModality(Modality.APPLICATION_MODAL);

            // Mostrar la ventana encima
            newStage.showAndWait(); // Bloquea hasta que se cierre

            // Actualiza los emails de visitantes
            visitorsEmails = manageVisitorsController.getSensorKit().getUsersEmailWithVisibleAcces();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @FXML
    public void changeWaterSource(Button buttonPressed) {
        lblHomeWell.setText(buttonPressed.getText());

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
                        FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/gui/view/basicUserHistory.fxml"));
                        Parent root = loader.load();

                        // Obtiene el controlador de la nueva ventana y le pasa el nombre del usuario
                        BasicUserHistoryController secondaryController = loader.getController();
                        secondaryController.setTimeInterval(timeInterval);
                        secondaryController.setEmail(email);
                        secondaryController.hiJohn();
                        secondaryController.changeWaterSource(button);
                        secondaryController.changeColorTimeInterval();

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

        // Carga los gráficos lineales
        phArc.getChildren().add(drawLinealGraph("ph"));
        turbidityArc.getChildren().add(drawLinealGraph("turbidity"));
        tdlArc.getChildren().add(drawLinealGraph("tdl"));
        totalResult.getChildren().add(drawLinealGraph("finalResult"));

        // Inicializa los emails de visitantes
        visitorsEmails = new Vector<>();
        // Añade los visitantes al vector - mira en que Sensor Kit estas
        SensorKit thisSensorKit = null;
        for (int i = 0; i < userFound.getOwnedSensorsKits().size(); i++) {
            if (userFound.getOwnedSensorsKits().get(i).getName().equals(lblHomeWell.getText())) {
                thisSensorKit = userFound.getOwnedSensorsKits().get(i);
            }
        }
        if (!thisSensorKit.getUsersEmailWithVisibleAcces().isEmpty()) {
            visitorsEmails = thisSensorKit.getUsersEmailWithVisibleAcces();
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

            // Configurar la ventana como modal (bloquea interacción con otras ventanas)
            newStage.initModality(Modality.APPLICATION_MODAL);

            // Mostrar la ventana encima
            newStage.showAndWait(); // Bloquea hasta que se cierre

            // Obtener el valor del TextField de la ventana secundaria
            isCompleted = secondaryController.getCompleted();
            if (isCompleted) {
                // Mira en que Sensor Kit estas
                SensorKit thisSensorKit = null;
                for (int i = 0; i < userFound.getOwnedSensorsKits().size(); i++) {
                    if (userFound.getOwnedSensorsKits().get(i).getName().equals(lblHomeWell.getText())) {
                        thisSensorKit = userFound.getOwnedSensorsKits().get(i);
                    }
                }

                // Agrega el Report al Usuario
                Report reportCreated = new Report(
                        JSonController.generateUniqueIdReports(JSonController.returnVectorFromJsonAArray()),
                        secondaryController.getReportName(), thisSensorKit.getName(),
                        userFound.getId(),
                        "Open",
                        secondaryController.getDepartment(),
                        secondaryController.getCategory(),
                        secondaryController.getNotes());
                userFound.getReportList().add(reportCreated);

                // Mira cual es el index de mi usuario
                Vector<User> usersList = JSonController.returnVectorFromJsonAArray();
                int i = 0;
                do {
                    if (usersList.get(i).getId() == userFound.getId()){
                        usersList.get(i).getReportList().add(reportCreated);
                        break;
                    }
                    i++;
                } while (i < usersList.size());
                JSonController.vectorToJson(usersList);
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
    public void settings(){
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

    @FXML
    public void viewMyReports() {
        // Carga la siguiente ventana
        try {
            // Cargar el contenido de la nueva ventana desde el archivo FXML
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/gui/view/basicUserReports.fxml"));
            Parent root = loader.load();

            // Obtiene el controlador de la nueva ventana y le pasa el nombre del usuario
            BasicUserReportsController controller = loader.getController();
            controller.setUserFound(userFound);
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
    public void deleteWaterSource(){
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

        if (delete & !userFound.getOwnedSensorsKits().isEmpty()) {
            // Mira en que Sensor Kit estas
            SensorKit thisSensorKit = null;
            for (int i = 0; i < userFound.getOwnedSensorsKits().size(); i++) {
                if (userFound.getOwnedSensorsKits().get(i).getName().equals(lblHomeWell.getText())) {
                    thisSensorKit = userFound.getOwnedSensorsKits().get(i);
                }
            }
            // Busca el index de tu usuario
            Vector<User> usersList = JSonController.returnVectorFromJsonAArray();
            int indexUser = -1;
            for (int i = 0; i < usersList.size(); i++) {
                if (usersList.get(i).getId() == userFound.getId()) {
                    indexUser = i;
                }
            }
            // Busca el index del Sensor Kit dentro de tu usuario
            int indexOwnerUserSensorKit = -1;
            for (int i = 0; i < usersList.get(indexUser).getOwnedSensorsKits().size(); i++) {
                if (usersList.get(indexUser).getOwnedSensorsKits().get(i).getId().equals(thisSensorKit.getId())) {
                    indexOwnerUserSensorKit = i;
                }
            }

            // Elimina el Sensor Kit de tu usuario
            usersList.get(indexUser).getOwnedSensorsKits().remove(indexOwnerUserSensorKit);
            // Elimina el Sensor Kit de los usuarios visitantes
            for (int i = 0; i < usersList.size(); i++) {
                for (int j = 0; j < usersList.get(i).getVisibleSensorsKits().size(); j++) {
                    if (usersList.get(i).getVisibleSensorsKits().get(j).getId().equals(thisSensorKit.getId())) {
                        usersList.get(i).getVisibleSensorsKits().remove(j);
                    }
                }
            }
            // Actualiza el JSon
            JSonController.vectorToJson(usersList);

            // Reinicia la ventana actual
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
    private void returnFromViewHistory() {
        int i = 0;
            do {
                Button button = (Button) btnsWaterSources.getChildren().get(i);
                if (button.getText().equals(lblHomeWell.getText())) {
                    break;
                }
                i++;
            } while (i < btnsWaterSources.getChildren().size());
        Button button = (Button) btnsWaterSources.getChildren().get(i);

        try {
            // Cargar el contenido de la nueva ventana desde el archivo FXML
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/gui/view/basicUser.fxml"));
            Parent root = loader.load();

            // Obtiene el controlador de la nueva ventana y le pasa el nombre del usuario
            BasicUserController secondaryController = loader.getController();
            secondaryController.setEmail(email);
            secondaryController.hiJohn();
            secondaryController.changeWaterSource(button);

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

    // Método que a base de tu email encuentra tu nombre
    public void hiJohn() {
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

    public void changeColorTimeInterval() {
        Button btnThisTimeInterval = (Button) btnsTimeIntervals.lookup("#btn" + timeInterval);

        if (btnThisTimeInterval != null) {
            btnThisTimeInterval.getStyleClass().remove("buttonTransparent");
            btnThisTimeInterval.getStyleClass().add("buttonAddSensor");

            // Deshabilitar separadores
            if (timeInterval.equals("Yesterday")) {separator1.setVisible(false);separator2.setVisible(false);}
            else if (timeInterval.equals("7D")) {separator2.setVisible(false);separator3.setVisible(false);}
            else if (timeInterval.equals("30D")) {separator3.setVisible(false);separator4.setVisible(false);}
            else if (timeInterval.equals("3M")) {separator4.setVisible(false);separator5.setVisible(false);}
            else if (timeInterval.equals("6M")) {separator5.setVisible(false);separator6.setVisible(false);}
            else if (timeInterval.equals("12M")) {separator6.setVisible(false);}
        }
    }

    @FXML
    private void viewHistoryYesterday() {
        if (!btnsWaterSources.getChildren().isEmpty() && !timeInterval.equals("Yesterday")) {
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
        if (!btnsWaterSources.getChildren().isEmpty() && !timeInterval.equals("7D")) {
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
        if (!btnsWaterSources.getChildren().isEmpty() && !timeInterval.equals("30D")) {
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
        if (!btnsWaterSources.getChildren().isEmpty() && !timeInterval.equals("3M")) {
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
        if (!btnsWaterSources.getChildren().isEmpty() && !timeInterval.equals("6M")) {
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
        if (!btnsWaterSources.getChildren().isEmpty() && !timeInterval.equals("12M")) {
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
            secondaryController.setEmail(email);
            secondaryController.hiJohn();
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
    public void setEmail(String newEmail) {email = newEmail;}
    public void setTimeInterval(String newTimeInterval) {timeInterval = newTimeInterval;}
}