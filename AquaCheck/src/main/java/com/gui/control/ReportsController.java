package com.gui.control;

import de.jensd.fx.glyphs.fontawesome.FontAwesomeIcon;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Cursor;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.StackPane;
import javafx.stage.Modality;
import javafx.stage.Stage;
import model.Report;
import model.SensorKit;
import model.User;

import java.util.Vector;
import java.util.stream.Collectors;

public class ReportsController {
    // Atributos
    private String email;

    private User userFound;

    @FXML
    private Button btnDeleteSelected;

    @FXML
    private Button btnClearFilters;

    @FXML
    private TextField txtFieldSearch;

    @FXML
    private StackPane notificationsBell;

    @FXML
    private FontAwesomeIcon configurationPane;

    @FXML
    private StackPane profilePane;

    @FXML
    private TableView<Report> reportsTable;

    @FXML
    private TableColumn<Report, Boolean> selectColumn;

    @FXML
    private TableColumn<Report, String> nameColumn;

    @FXML
    private TableColumn<Report, String> sensorkitColumn;

    @FXML
    private TableColumn<Report, Integer> userIdColumn;

    @FXML
    private TableColumn<Report, String> statusColumn;

    @FXML
    private TableColumn<Report, String> dateColumn;

    @FXML
    private TableColumn<Report, String> departmentColumn;

    @FXML
    private TableColumn<Report, String> categotyColumn;

    @FXML
    private TableColumn<Report, String> noteColumn;

    @FXML
    private ComboBox<String> cbStatus;

    @FXML
    private ComboBox<String> cbCategories;

    @FXML
    private ComboBox<String> cbDepartments;

    private ObservableList<Report> data;

    // Métodos
    public void initializeManually() {
        // Encuentra el userFound
        Vector<User> usersList = JSonController.returnVectorFromJsonAArray();
        userFound = null;
        // Encuentra el usuario que usa ese email
        for (int i = 0; i < usersList.size(); i++){
            if (usersList.get(i).getEmail().equals(email)){
                userFound = usersList.get(i);
            }
        }
    }

    public void initialize() {
        // Cambia el cursor a la mano cuando estas encima de los iconos
        notificationsBell.setOnMouseEntered(event -> notificationsBell.setCursor(Cursor.HAND));
        configurationPane.setOnMouseEntered(event -> configurationPane.setCursor(Cursor.HAND));
        profilePane.setOnMouseEntered(event -> profilePane.setCursor(Cursor.HAND));

        // ================= TABLA =====================================================================
        // Configurar los ComboBox
        cbStatus.getItems().addAll("All Status" , "Open", "Investigating", "Resolved", "Closed");
        cbCategories.getItems().addAll("All Categories" , "Ph Analysis", "Turbidity Analysis", "TDS Analysis", "Calibration", "Data Trends", "Sensor Issues", "Contamination Alert");
        cbDepartments.getItems().addAll("All Departments" , "Water Quality", "Maintenance", "Analysis", "Emergency Response");

        // Configura las columnas de la tabla (s: nombreAtributoReport)
        selectColumn.setCellValueFactory(new PropertyValueFactory<>("selected"));
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        sensorkitColumn.setCellValueFactory(new PropertyValueFactory<>("sensorKitReported"));
        userIdColumn.setCellValueFactory(new PropertyValueFactory<>("userId"));
        statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));
        dateColumn.setCellValueFactory(new PropertyValueFactory<>("timestamp"));
        departmentColumn.setCellValueFactory(new PropertyValueFactory<>("department"));
        categotyColumn.setCellValueFactory(new PropertyValueFactory<>("category"));
        noteColumn.setCellValueFactory(new PropertyValueFactory<>("note"));

        data = FXCollections.observableArrayList();
        // Agrega todos los Reports de todos los usuarios
        Vector<User> usersList = JSonController.returnVectorFromJsonAArray();
        for (int i = 0; i < usersList.size(); i++){
            data.addAll(usersList.get(i).getReportList());
        }
        reportsTable.setItems(data);
        // =============================================================================================
        // Agregar un Listener a los ComboBox's con una función
        cbStatus.valueProperty().addListener((observable, oldValue, newValue) -> applyFilters());
        cbCategories.valueProperty().addListener((observable, oldValue, newValue) -> applyFilters());
        cbDepartments.valueProperty().addListener((observable, oldValue, newValue) -> applyFilters());
        // Agregar un listener al TextField de search
        txtFieldSearch.textProperty().addListener((observable, oldValue, newValue) -> {applyFilters();});
    }

    private void applyFilters() {
        String selectedStatus = cbStatus.getValue();
        String selectedCategory = cbCategories.getValue();
        String selectedDepartment = cbDepartments.getValue();
        String searchText = txtFieldSearch.getText().toLowerCase();

        // Crear la lista filtrada a partir de los datos originales
        ObservableList<Report> filteredData = FXCollections.observableArrayList();
        for (Report report : data) {
            // Filtros de Combo Box
            boolean matchesStatus = selectedStatus == null || selectedStatus.equals("All Status") || report.getStatus().equals(selectedStatus);
            boolean matchesCategory = selectedCategory == null || selectedCategory.equals("All Categories") || report.getCategory().equals(selectedCategory);
            boolean matchesDepartment = selectedDepartment == null || selectedDepartment.equals("All Departments") || report.getDepartment().equals(selectedDepartment);

            // Filtros de barra de Búsqueda
            boolean matchesSearch = report.getName().toLowerCase().contains(searchText);

            if (matchesStatus && matchesCategory && matchesDepartment && matchesSearch) {
                filteredData.add(report);
            }
        }

        // Actualiza la tabla con los datos filtrados
        reportsTable.setItems(filteredData);
    }

    @FXML
    public void clearFilters() {
        // Combo Box's
        cbStatus.setValue("All Status");
        cbDepartments.setValue("All Departments");
        cbCategories.setValue("All Categories");

        // Search TextField
        txtFieldSearch.setText("");
    }

    @FXML
    public void deleteRow() {
        int selectedIndex = reportsTable.getSelectionModel().getSelectedIndex();

        // Verifica si hay una fila seleccionada
        if (selectedIndex >= 0) {
            data.remove(selectedIndex);
            reportsTable.setItems(data);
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
        if (clickedBtn){JSonController.openNewWindow("AquaCheck - Log In","/com/gui/view/login.fxml", btnDeleteSelected);}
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
        int selectedIndex = reportsTable.getSelectionModel().getSelectedIndex();

        // Verifica si hay una fila seleccionada
        if (selectedIndex >= 0) {
            // Busca el objeto SensorKit
            SensorKit sensorKit = null;
            int userIndex = -1;
            Vector<User> usersList = JSonController.returnVectorFromJsonAArray();
            int i = 0;
            do {
                if (usersList.get(i).getId() == data.get(selectedIndex).getUserId()) {
                    userIndex = i;
                    break;
                }
                i++;
            } while (i < usersList.size());
            i = 0;
            do {
                if (usersList.get(userIndex).getOwnedSensorsKits().get(i).getName().equals(data.get(selectedIndex).getSensorKitReported())) {
                    sensorKit = usersList.get(userIndex).getOwnedSensorsKits().get(i);
                    break;
                }
                i++;
            } while (i < usersList.get(userIndex).getOwnedSensorsKits().size());

            // Carga la siguiente ventana
            try {
                // Cargar el contenido de la nueva ventana desde el archivo FXML
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/gui/view/technicianWaterSources.fxml"));
                Parent root = loader.load();

                // Obtiene el controlador de la nueva ventana y le pasa el nombre del usuario
                TechnicianWaterSourcesController secondaryController = loader.getController();
                secondaryController.setUserFound(userFound);
                secondaryController.hiJohn();
                secondaryController.initializeManually(sensorKit);

                // Obtener la ventana actual (Stage)
                Stage stage = (Stage) btnClearFilters.getScene().getWindow();

                // Start fade-out transition
                JSonController.createTransition(stage, "AquaCheck - Technician User", root).play();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
        else {
            System.out.println("No has seleccionado una fila ventana OK");
        }
    }

    // Getters & Setters
    public void setEmail(String newEmail){email = newEmail;}
}