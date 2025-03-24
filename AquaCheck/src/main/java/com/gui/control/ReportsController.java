package com.gui.control;

import de.jensd.fx.glyphs.fontawesome.FontAwesomeIcon;
import javafx.beans.value.ChangeListener;
import javafx.beans.value.ObservableValue;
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
    private Button btnClearFilters;

    @FXML
    private Button btnInvestigatingCase;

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
    private TableColumn<Report, String> visualizeColumn;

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

    @FXML
    private Label lblnReports;

    private ObservableList<Report> data;

    // Métodos
    public void initializeManually() {
        // Encuentra el userFound
        //Vector<User> usersList = JSonController.returnVectorFromJsonAArray();
        Vector<User> usersList = ConnectionDB.selectUsers();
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
        cbStatus.getItems().addAll("All Status" , "Open", "Investigating", "Closed");
        cbCategories.getItems().addAll("All Categories" , "Ph Analysis", "Turbidity Analysis", "TDS Analysis", "Calibration", "Data Trends", "Sensor Issues", "Contamination Alert");
        cbDepartments.getItems().addAll("All Departments" , "Water Quality", "Maintenance", "Analysis", "Emergency Response");

        // Configura las columna de la tabla (s: nombreAtributoReport)
        visualizeColumn.setCellFactory(col -> new TableCell<Report, String>() {
            private final Hyperlink hyperlink = new Hyperlink("View");

            {
                // Estilo al texto
                hyperlink.setStyle("-fx-text-fill: gray;");

                hyperlink.setOnAction(event -> {
                    int rowIndex = getIndex();
                    viewWaterSources(rowIndex);
                });
            }

            // Función que maneja el cambio visual de la celda en función de su valor y estado
            @Override
            protected void updateItem(String item, boolean empty) {
                super.updateItem(item, empty);
                setGraphic(empty ? null : hyperlink);
            }
        });
        visualizeColumn.setMaxWidth(1800);  // Ancho máximo en Px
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

        // Añadir un listener para cuando se seleccione una fila
        reportsTable.getSelectionModel().selectedItemProperty().addListener(new ChangeListener<Report>() {
            @Override
            public void changed(ObservableValue<? extends Report> observable, Report oldValue, Report newValue) {
                if (newValue != null) {
                    // Obtener el índice de la fila seleccionada
                    int selectedIndex = reportsTable.getSelectionModel().getSelectedIndex();
                    if (reportsTable.getItems().get(selectedIndex).getStatus().equals("Closed")) {
                        btnInvestigatingCase.setDisable(true);
                    } else {btnInvestigatingCase.setDisable(false);}
                }
            }
        });

        // Actualiza el Label de cuantas filas hay o reportes
        if (data.size() == 1) {lblnReports.setText(data.size() + " Report");}
        else {lblnReports.setText(data.size() + " Reports");}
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

        // Restaurar los datos originales directamente en caso pongas All...
        if ("All Status".equals(selectedStatus) &&
            "All Categories".equals(selectedCategory) &&
            "All Departments".equals(selectedDepartment) &&
            searchText.isEmpty()) {

            reportsTable.setItems(data);
            reportsTable.refresh();
            return;
        }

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
        // Resetear los filtros
        cbStatus.setValue("All Status");
        cbDepartments.setValue("All Departments");
        cbCategories.setValue("All Categories");
        txtFieldSearch.setText("");

        // Restaurar los datos originales
        reportsTable.setItems(data);
        // Refrescar la tabla
        reportsTable.refresh();
    }

    @FXML
    public void changeStatus() {
        int selectedIndex = reportsTable.getSelectionModel().getSelectedIndex();

        // Verifica si hay una fila seleccionada
        if (selectedIndex >= 0) {
            // Muestra en la tabla
            data.get(selectedIndex).setStatus("Closed");
            reportsTable.refresh();                     // Refresca la tabla para mostrar los cambios

            // Actualiza el Json con el report con estado 'closed'
            Vector<User> usersList = JSonController.returnVectorFromJsonAArray();

            // Encuentra el index del usuario que realizó el Report
            int i = 0;
            do {
               // if (usersList.get(i).getId() == data.get(selectedIndex).getUserId()) {break;}
                i++;
            } while (i < usersList.size());

            // Encuentra el index del Report para modificar su status
            int j = 0;
            do {
                if (usersList.get(i).getReportList().get(j).getId() == data.get(selectedIndex).getId()){break;}
                j++;
            } while (j < usersList.get(i).getReportList().size());

            usersList.get(i).getReportList().get(j).setStatus("Closed");

            JSonController.vectorToJson(usersList);
        }
    }

    @FXML
    public void changeStatus2() {
        int selectedIndex = reportsTable.getSelectionModel().getSelectedIndex();

        // Verifica si hay una fila seleccionada
        if (selectedIndex >= 0) {
            // Muestra en la tabla
            data.get(selectedIndex).setStatus("Investigating");
            reportsTable.refresh();                     // Refresca la tabla para mostrar los cambios

            // Actualiza el Json con el report con estado 'Investigating'
            Vector<User> usersList = JSonController.returnVectorFromJsonAArray();

            // Encuentra el index del usuario que realizó el Report
            int i = 0;
            do {
                //if (usersList.get(i).getId() == data.get(selectedIndex).getUserId()) {break;}
                i++;
            } while (i < usersList.size());

            // Encuentra el index del Report para modificar su status
            int j = 0;
            do {
                if (usersList.get(i).getReportList().get(j).getId() == data.get(selectedIndex).getId()){break;}
                j++;
            } while (j < usersList.get(i).getReportList().size());

            usersList.get(i).getReportList().get(j).setStatus("Investigating");

            JSonController.vectorToJson(usersList);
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
        if (clickedBtn){JSonController.openNewWindow("AquaCheck - Log In","/com/gui/view/login.fxml", btnClearFilters);}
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
    public void viewWaterSources(int selectedIndex) {
        //int selectedIndex = reportsTable.getSelectionModel().getSelectedIndex();

        // Verifica si hay una fila seleccionada
        if (selectedIndex >= 0) {
            Report selectedReport = reportsTable.getItems().get(selectedIndex);
            //int userId = selectedReport.getUserId();

            // Busca el objeto SensorKit
            SensorKit sensorKit = null;
            int userIndex = -1;
            Vector<User> usersList = JSonController.returnVectorFromJsonAArray();
            int i = 0;
            do {
                /*if (usersList.get(i).getId() == userId) {
                    userIndex = i;
                    break;
                }*/
                i++;
            } while (i < usersList.size());
            i = 0;
            do {
               /* if (usersList.get(userIndex).getOwnedSensorsKits().get(i).getName().equals(selectedReport.getSensorKitReported())) {
                    sensorKit = usersList.get(userIndex).getOwnedSensorsKits().get(i);
                    break;
                }*/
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
    }

    // Getters & Setters
    public void setEmail(String newEmail){email = newEmail;}
}