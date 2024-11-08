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

    // Métodos
    @FXML
    public void start() {
        StackPane root = new StackPane();
        // Etiqueta para el título
        //Label titleLabel = new Label("pH Level");
        //titleLabel.setStyle("-fx-font-size: 14px; -fx-font-weight: bold;");

        // Etiqueta para el valor de pH
        phValue = new Label();
        phValue.setStyle("-fx-font-size: 24px; -fx-font-weight: bold;");
        setPHValue(7.2); // Valor inicial de pH

        // Crear el arco
        Arc arc = new Arc();
        arc.setRadiusX(80);
        arc.setRadiusY(80);
        arc.setStartAngle(180); // Comienza desde la mitad
        arc.setLength(calculateArcLength(7.2)); // Longitud del arco basada en el valor
        arc.setType(ArcType.OPEN);
        arc.setStroke(Color.GREEN);
        arc.setStrokeWidth(15);
        arc.setFill(null);

        // Agregar elementos al StackPane
        //root.getChildren().addAll(arc, titleLabel, phValue);
    }

    // Método para actualizar el valor de pH
    public void setPHValue(double phValue) {
        //phValue.setText(String.format("%.1f", phValue));
        // Aquí podrías actualizar el color del arco o su longitud dependiendo del valor
    }

    // Método para calcular la longitud del arco basado en el valor de pH
    private double calculateArcLength(double phValue) {
        return (phValue / 14) * 180; // 180 grados es el arco máximo
    }
}