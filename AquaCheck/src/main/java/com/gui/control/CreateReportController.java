package com.gui.control;

import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;

public class CreateReportController {

    @FXML
    private ComboBox<String> categoryComboBox;

    @FXML
    private ComboBox<String> departmentComboBox;

    @FXML
    public void initialize() {
        // Add items to Category ComboBox
        categoryComboBox.getItems().addAll(
                "pH Analysis",
                "TDS Analysis",
                "Turbidity Analysis",
                "Calibration",
                "Maintenance",
                "Contamination Alert"

        );

        // Add items to Department ComboBox
        departmentComboBox.getItems().addAll(
                "Analysis",
                "Maintenance",
                "Water Quality",
                "Emergency Response"
        );
    }
}
