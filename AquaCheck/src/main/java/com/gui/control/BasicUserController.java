package com.gui.control;

import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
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
    private StackPane phArc;

    @FXML
    private StackPane turbidityArc;

    @FXML
    private StackPane tdlArc;

    @FXML
    private HBox totalResult;

    // Métodos
    // Método que se ejecuta al iniciar
    @FXML
    public void initialize() {
        // Lee de algún lugar
        double ph = 6;                    // 0 a 14 - 7 es óptimo
        double turbidity = 0.8;             // 0 a 5 NTU - Mientras menos es mejor
        double tdl = 1100;                  // 0 a 1200 mg/L - Mientras menos es mejor

        // PH
        // Agregar ambos arcos a un Group y este al StackPane
        Arc[] phArcs = createTwoArcs(100, calculatePhArcLength(ph));
        Group phArcsGroup = new Group(phArcs[0], phArcs[1]);
        phArc.getChildren().addAll(phArcsGroup);
        // Actualizar la etiqueta de Ph
        phValue.setText(String.valueOf(ph));
        // Animar el arco superior del pH
        //animateArc(phArcs[1], calculatePhArcLength(ph), 2.0);

        // TURBIDITY
        // Agregar ambos arcos a un Group y este al StackPane
        Arc[] turbidityArcs = createTwoArcs(100, calculateTurbidityArcLength(turbidity));
        Group turbidityArcsGroup = new Group(turbidityArcs[0], turbidityArcs[1]);
        turbidityArc.getChildren().addAll(turbidityArcsGroup);
        // Actualizar la etiqueta de turbidity
        turbidityValue.setText(String.valueOf(turbidity));
        // Animar el arco superior de turbidity
        //animateArc(turbidityArcs[1], calculateTurbidityArcLength(turbidity), 2.0);

        // TDL
        // Agregar ambos arcos a un Group y este al StackPane
        Arc[] tdlArcs = createTwoArcs(100, calculateTDLArcLength(tdl));
        Group tdlArcsGroup = new Group(tdlArcs[0], tdlArcs[1]);
        tdlArc.getChildren().addAll(tdlArcsGroup);
        // Actualizar la etiqueta de tdl
        tdlValue.setText(String.valueOf(tdl));
        // Animar el arco superior de turbidity
        //animateArc(tdlArcs[1], calculateTDLArcLength(tdl), 2.0);

        // TOTAL RESULT
        Rectangle[] recs = createFinalResult(ph, turbidity, tdl);
        Group totalResultRectsGroup = new Group(recs[0], recs[1]);
        // Colocar el Group en un contenedor
        totalResult.getChildren().add(totalResultRectsGroup);
    }

    private Arc[] createTwoArcs(int size,double lenghtUpperArc){
        Arc[] arcs = new Arc[2];

        // Crear el segundo semicírculo (Light Green)
        Arc lowerArc = new Arc(0, 0, size, size, 0, 180);
        lowerArc.setFill(null);
        lowerArc.setStroke(Color.GREEN);
        lowerArc.setStrokeWidth(15);
        lowerArc.setType(ArcType.OPEN);

        // Crear el primer semicírculo (Green)
        // Arc(centerX, centerY, radiusX, radiusY, startAngle, length)
        Arc upperArc = new Arc(lowerArc.getLayoutX(), lowerArc.getLayoutY(), size, size, 0, 180 - lenghtUpperArc);
        upperArc.setFill(null);
        upperArc.setStroke(Color.LIGHTGREEN);
        upperArc.setStrokeWidth(15);
        upperArc.setType(ArcType.OPEN);

        arcs[0] = lowerArc;  // Primer arco
        arcs[1] = upperArc;  // Segundo arco
        return arcs;
    }

    private Rectangle[] createFinalResult(double ph, double turbidity, double tdl){
        Rectangle[] recs = new Rectangle[2];
        double percentage = 0;

        // Cálculo del porcentaje de potabilidad del agua
        percentage = 33.33;
        // . . .

        // Longitud y alto del rectángulo
        Rectangle underRect = new Rectangle(1200, 20);
        Rectangle upperrRect = new Rectangle(calculateFinalResultRectangleLength(percentage), 20);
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

    // Método para calcular la longitud del rectángulo final
    private double calculateFinalResultRectangleLength(double percentage) {
        return (percentage / 100) * 1200; // 1200 es el rectángulo máximo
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

    // Método que anima el arco (arco a animar, length final del arco, duración de la animación)
    private void animateArc(Arc arc, double targetLength, double durationInSeconds) {
        // Crear un KeyValue que anima la propiedad length del arco
        KeyValue keyValue = new KeyValue(arc.lengthProperty(), targetLength);
        System.out.println(targetLength);
        // Crear un KeyFrame con la duración especificada
        KeyFrame keyFrame = new KeyFrame(Duration.seconds(durationInSeconds), keyValue);

        // Crear la animación (Timeline)
        Timeline timeline = new Timeline(keyFrame);
        timeline.play();
    }

    // Getters & Setters
    public void setEmail(String newEmail){email = newEmail;}
}