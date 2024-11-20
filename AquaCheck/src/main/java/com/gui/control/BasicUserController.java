package com.gui.control;

import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Arc;
import javafx.scene.shape.ArcType;
import javafx.scene.Group;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;
import javafx.util.Duration;
import javafx.animation.KeyFrame;
import javafx.animation.KeyValue;
import javafx.animation.Timeline;
import model.User;

import java.util.Vector;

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

    // Métodos
    // Método que se ejecuta al iniciar
    @FXML
    public void initialize() {
        // Lee de algún lugar
        double ph = 5;                      // 0 a 14 - 7 es óptimo
        double turbidity = 0.8;             // 0 a 5 NTU - Mientras menos es mejor
        double tdl = 700;                  // 0 a 1200 mg/L - Mientras menos es mejor

        // PH
        // Agregar ambos arcos a un Group y este al StackPane
        Arc[] phArcs = createTwoArcs(100, calculatePhArcLength(ph));
        Group phArcsGroup = new Group(phArcs[0], phArcs[1]);
        phArc.getChildren().addAll(phArcsGroup);
        // Actualizar la etiqueta de Ph
        phValue.setText(String.valueOf(ph));
        updateArcColor(phArcs[1], phArcs[0], ph, "ph");

        // TURBIDITY
        // Agregar ambos arcos a un Group y este al StackPane
        Arc[] turbidityArcs = createTwoArcs(100, calculateTurbidityArcLength(turbidity));
        Group turbidityArcsGroup = new Group(turbidityArcs[0], turbidityArcs[1]);
        turbidityArc.getChildren().addAll(turbidityArcsGroup);
        // Actualizar la etiqueta de turbidity
        turbidityValue.setText(String.valueOf(turbidity));
        updateArcColor(turbidityArcs[1], turbidityArcs[0], turbidity, "turbidity");

        // TDL
        // Agregar ambos arcos a un Group y este al StackPane
        Arc[] tdlArcs = createTwoArcs(100, calculateTDLArcLength(tdl));
        Group tdlArcsGroup = new Group(tdlArcs[0], tdlArcs[1]);
        tdlArc.getChildren().addAll(tdlArcsGroup);
        // Actualizar la etiqueta de tdl
        tdlValue.setText(String.valueOf(tdl));
        updateArcColor(tdlArcs[1], tdlArcs[0], tdl, "tdl");

        // TOTAL RESULT
        double finaPercentage = calculateFinalResult(ph, turbidity, tdl);
        Rectangle[] recs = createTwoRectangles(finaPercentage);
        Group totalResultRectsGroup = new Group(recs[0], recs[1]);
        totalResult.getChildren().add(totalResultRectsGroup);
        animateRectangle(recs[1], 1.5, finaPercentage);
        assignFinalLetter(finaPercentage);
    }

    private Arc[] createTwoArcs(int size,double lenghtUpperArc){
        Arc[] arcs = new Arc[2];

        // Crear el segundo semicírculo (Light Green)
        Arc lowerArc = new Arc(0, 0, size, size, 0, 180);
        lowerArc.setFill(null);
        lowerArc.setStroke(Color.BLACK);
        lowerArc.setStrokeWidth(15);
        lowerArc.setType(ArcType.OPEN);

        // Crear el primer semicírculo (Green)
        // Arc(centerX, centerY, radiusX, radiusY, startAngle, length)
        Arc upperArc = new Arc(lowerArc.getLayoutX(), lowerArc.getLayoutY(), size, size, 0, 180 - lenghtUpperArc);
        upperArc.setFill(null);
        upperArc.setStroke(Color.DARKGRAY);
        upperArc.setStrokeWidth(15);
        upperArc.setType(ArcType.OPEN);

        arcs[0] = lowerArc;  // Primer arco
        arcs[1] = upperArc;  // Segundo arco
        return arcs;
    }

    // Método para cambiar el color del arco basado en el valor y tipo de parámetro
    private void updateArcColor(Arc lowerArc, Arc upperArc, double value, String parameterType) {
        Color lightColor;
        Color fullColor;
        switch (parameterType) {
            case "ph":
                /*
                  Seguro: pH 6.5 - 8.5
                  Moderadamente Seguro: pH 6.0 - 6.4
                  Riesgo: pH 5.0 - 5.9 ó pH 8.6 - 9.5
                  Peligro: pH < 5.0 o pH > 9.51
               */
                if (value <= 8.5 & value >= 6.5) {
                    lightColor = Color.LIGHTGREEN;
                    fullColor = Color.GREEN;
                } else if (value < 6.5 & value >= 6.0) {
                    lightColor = Color.LIGHTYELLOW;
                    fullColor = Color.YELLOW;
                } else if ((value < 6 & value >= 5) || (value <= 9.5 & value > 8.5)) {
                    lightColor =  Color.rgb(255, 240, 180);   //LIGHTORANGE
                    fullColor = Color.ORANGE;
                } else {
                    lightColor = Color.rgb(255, 150, 150);  //LIGHTRED
                    fullColor = Color.RED;
                }
                break;
            case "turbidity":
                /*
                  Seguro: NTU 0 - 1
                  Moderadamente Seguro: NTU 1.1 - 2
                  Riesgo: NTU 2.1 - 3
                  Peligro: NTU 3.1 - 5
               */
                if (value <= 1 & value >= 0) {
                    lightColor = Color.LIGHTGREEN;
                    fullColor = Color.GREEN;
                } else if (value <= 2 & value > 1) {
                    lightColor = Color.LIGHTYELLOW;
                    fullColor = Color.YELLOW;
                } else if (value <= 3 & value > 2) {
                    lightColor =  Color.rgb(255, 240, 180);   //LIGHTORANGE
                    fullColor = Color.ORANGE;
                } else {
                    lightColor = Color.rgb(255, 150, 150);  //LIGHTRED
                    fullColor = Color.RED;
                }
                break;
            case "tdl":
                /*
                  Seguro: mg/L 0 - 200
                  Moderadamente Seguro: mg/L 201 - 400
                  Riesgo: mg/L 401 - 800
                  Peligro: mg/L 801 - 1200
               */
                if (value <= 200 & value >= 0) {
                    lightColor = Color.LIGHTGREEN;
                    fullColor = Color.GREEN;
                } else if (value <= 400 & value > 200) {
                    lightColor = Color.LIGHTYELLOW;
                    fullColor = Color.YELLOW;
                } else if (value <= 800 & value > 400) {
                    lightColor =  Color.rgb(255, 240, 180);   //LIGHTORANGE
                    fullColor = Color.ORANGE;
                } else {
                    lightColor = Color.rgb(255, 150, 150);  //LIGHTRED
                    fullColor = Color.RED;
                }
                break;
            default:
                // Valor predeterminado en caso de error
                fullColor = Color.CYAN;
                lightColor = Color.CYAN;
                break;
        }
        lowerArc.setStroke(lightColor);
        upperArc.setStroke(fullColor);
    }

    private Rectangle[] createTwoRectangles(double percentage){
        Rectangle[] recs = new Rectangle[2];

        // Longitud y alto del rectángulo
        Rectangle underRect = new Rectangle(1200, 20);
        Rectangle upperrRect = new Rectangle((percentage / 100) * 1200, 20);
        // Borde circular
        underRect.setArcWidth(30);
        underRect.setArcHeight(30);
        upperrRect.setArcWidth(30);
        upperrRect.setArcHeight(30);
        // Colores
        underRect.setFill(Color.LIGHTGREEN);
        upperrRect.setFill(Color.GREEN);
        underRect.setStroke(null);
        upperrRect.setStroke(null);

        recs[0] = underRect;
        recs[1] = upperrRect;
        return recs;
    }

    // Método que calcula el lenght de la barra final y asigna una letra final
    private double calculateFinalResult(double ph, double turbidity, double tdl) {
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
        //System.out.println(percentage);
        return percentage;
    }

    // Método para calcular la longitud del arco basado en el valor de pH
    private double calculatePhArcLength(double phValue) {
        // Si el pH es 7, el arco es 180 grados
        // A medida que el pH se aleja de 7, el arco disminuye
        double distanceFromIdeal = Math.abs(phValue - 7);  // Distancia al valor ideal de pH (7)
        return Math.max(0, ((7 - distanceFromIdeal) / 7) * 180);  // Max para que si sale valor negativo, tome el 0
    }

    // Método para calcular la longitud del arco basado en el valor de turbidity
    private double calculateTurbidityArcLength(double turbidityValue) {
        // Mientras menos sea la turbidad, más longitud de arco tendrá
        return ((5 - turbidityValue) / 5) * 180; // 180 grados es el arco máximo
    }

    // Método para calcular la longitud del arco basado en el valor de tdl
    private double calculateTDLArcLength(double tdlValue) {
        // Mientras menos sea tdl, más longitud de arco tendrá
        return ((1200 - tdlValue) / 1200) * 180; // 180 grados es el arco máximo
    }

    // Método que a base de tu email encuentra tu nombre
    public void hiJohn(){
        Vector<User> usersList = JSonController.returnVectorFromJsonAArray();
        User userFound = null;

        // Encuentra el usuario que usa ese email
        for (int i = 0; i < usersList.size(); i++){
            if (usersList.get(i).getEmail().equals(email)){
                userFound = usersList.get(i);
            }
        }

        String name = userFound.getName();
        lblHi.setText("Hi, " + name);
        lblHomeWell.setText(name + "'s Home Well");
    }

    // Método que anima el rectángulo de result
    private void animateRectangle(Rectangle rectangle, double duration, double percentage) {
        // Animar el ancho del rectángulo
        KeyValue widthStart = new KeyValue(rectangle.widthProperty(), 0);
        KeyValue widthEnd = new KeyValue(rectangle.widthProperty(), (percentage / 100) * 1200);

        // Crear KeyFrames
        KeyFrame startFrame = new KeyFrame(Duration.ZERO, widthStart);
        KeyFrame endFrame = new KeyFrame(Duration.seconds(duration), widthEnd);

        // Crear la animación con Timeline
        Timeline timeline = new Timeline(startFrame, endFrame);
        timeline.setAutoReverse(true);
        timeline.play();
    }

    // Método que asigna la calificación final en base al porcentaje obtenido
    private void assignFinalLetter(double percentage){
        if (percentage >= 80){
            // A
            finalLetter.setText("A");
            finalLetter.setTextFill(Color.GREEN);
        } else if (percentage >= 60) {
            // B
            finalLetter.setText("B");
            finalLetter.setTextFill(Color.web("#00ff00"));
        } else if (percentage >= 40) {
            // C
            finalLetter.setText("C");
            finalLetter.setTextFill(Color.web("#e6e600"));
        } else if (percentage >= 20) {
            // D
            finalLetter.setText("D");
            finalLetter.setTextFill(Color.web("#ffa500"));
        } else {
            // E
            finalLetter.setText("E");
            finalLetter.setTextFill(Color.RED);
        }
    }

    // Getters & Setters
    public void setEmail(String newEmail){email = newEmail;}
}