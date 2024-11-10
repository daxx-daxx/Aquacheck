package com.gui.control;

import javafx.fxml.FXML;
import javafx.scene.Scene;
import javafx.scene.control.Label;
import javafx.scene.layout.StackPane;
import javafx.scene.paint.Color;
import javafx.scene.shape.Arc;
import javafx.scene.shape.ArcType;
import javafx.stage.Stage;

public class BasicUserController {
    // Atributos
    @FXML
    private Label phValue;

    @FXML
    private StackPane ph;

    @FXML
    private StackPane turbidity;

    @FXML
    private StackPane tdl;

    // Métodos
    // Método que se ejecuta al iniciar
    @FXML
    public void initialize() {
        // Crear el fondo claro del arco
        Arc arcBackgroundArc = new Arc();
        arcBackgroundArc.setCenterX(0); // Centro en X
        arcBackgroundArc.setCenterY(0); // Centro en Y
        arcBackgroundArc.setRadiusX(80);
        arcBackgroundArc.setRadiusY(80);
        arcBackgroundArc.setStartAngle(0); // Posición inicial en la mitad superior
        arcBackgroundArc.setLength(180); // Semicírculo completo como fondo
        arcBackgroundArc.setType(ArcType.OPEN);
        arcBackgroundArc.setStroke(Color.LIGHTGREEN);
        arcBackgroundArc.setStrokeWidth(20);
        arcBackgroundArc.setFill(null);

        // Crear el arco de progreso
        Arc arc = new Arc();
        arc.setCenterX(0); // Centro en X
        arc.setCenterY(0); // Centro en Y
        arc.setRadiusX(80);
        arc.setRadiusY(80);
        arc.setStartAngle(0); // Posición inicial en la mitad superior
        arc.setLength(calculateArcLength(7.0)); // Longitud del arco basada en el valor de pH
        arc.setType(ArcType.OPEN);
        arc.setStroke(Color.GREEN);
        arc.setStrokeWidth(20);
        arc.setFill(null);

        // Agregar ambos arcos y las etiquetas al StackPane
        ph.getChildren().addAll(arcBackgroundArc, arc);
    }

    // Método para calcular la longitud del arco basado en el valor de pH
    private double calculateArcLength(double phValue) {
        return (phValue / 14) * 180; // 180 grados es el arco máximo
    }
}