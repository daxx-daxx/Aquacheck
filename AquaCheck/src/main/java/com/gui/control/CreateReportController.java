package com.gui.control;

import javafx.fxml.FXML;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.stage.Stage;

public class CreateReportController {
    // Atributos
    @FXML
    private TextField txtFieldReportName;

    @FXML
    private TextArea txtFieldNotes;

    @FXML
    private ComboBox<String> cbCategory;

    @FXML
    private ComboBox<String> cbDepartment;

    private boolean isCompleted = false;

    // Métodos
    @FXML
    public void initialize() {
        cbCategory.getItems().addAll(
                "Ph Analysis",
                "Turbidity Analysis",
                "TDS Analysis",
                "Calibration",
                "Maintenance",
                "Data Trends",
                "Sensor Issues",
                "Contamination Alert"
        );

        cbDepartment.getItems().addAll(
                "Water Quality",
                "Maintenance",
                "Analysis",
                "Emergency Response"
        );
    }

    @FXML
    public void btnCreateReport() {
        isCompleted = true;
        // Verifica que se haya rellenado
        if (txtFieldReportName.getText().isEmpty()) {
            if (!txtFieldReportName.getStyleClass().contains("red-border")){
                txtFieldReportName.getStyleClass().add("red-border");
            }
            isCompleted = false;
        } else {
            txtFieldReportName.setText(txtFieldReportName.getText().trim());
            txtFieldReportName.getStyleClass().remove("red-border");
        }

        if (txtFieldNotes.getText().isEmpty()) {
            if (!txtFieldNotes.getStyleClass().contains("red-border")) {
                txtFieldNotes.getStyleClass().add("red-border");
            }
            isCompleted = false;
        } else {
            txtFieldNotes.setText(txtFieldNotes.getText().trim());
            txtFieldNotes.getStyleClass().remove("red-border");
        }

        if (cbCategory.getValue() == null){
            isCompleted = false;
        }

        if (cbDepartment.getValue() == null){
            isCompleted = false;
        }

        if (isCompleted){
            // Obtener el Stage actual (ventana)
            Stage stage = (Stage) cbCategory.getScene().getWindow();
            // Cerrar la ventana
            stage.close();
        }
    }

    // Getters & Setters
    public String getReportName() {return txtFieldReportName.getText();}
    public String getNotes() {return txtFieldNotes.getText();}
    public String getCategory() {return cbCategory.getValue();}
    public String getDepartment() {return cbDepartment.getValue();}
    public boolean getCompleted() {return isCompleted;}
}