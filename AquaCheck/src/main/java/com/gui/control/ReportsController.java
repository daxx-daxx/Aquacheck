package com.gui.control;

import de.jensd.fx.glyphs.fontawesome.FontAwesomeIcon;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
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
import javafx.scene.image.Image;
import javafx.scene.layout.StackPane;
import javafx.stage.Modality;
import javafx.stage.Stage;
import model.Report;
import model.User;
import model.WaterSource;

import java.util.Map;
import java.util.Vector;
import java.util.stream.Collectors;

public class ReportsController {
    // Atributos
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
    private TableColumn<Report, String> waterSourceReported;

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
        waterSourceReported.setCellValueFactory(new PropertyValueFactory<>("idWaterSourceReported"));
        userIdColumn.setCellValueFactory(new PropertyValueFactory<>("userId"));
        statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));
        dateColumn.setCellValueFactory(new PropertyValueFactory<>("timestamp"));
        departmentColumn.setCellValueFactory(new PropertyValueFactory<>("department"));
        categotyColumn.setCellValueFactory(new PropertyValueFactory<>("category"));
        noteColumn.setCellValueFactory(new PropertyValueFactory<>("note"));

        // Mapeo de IDs a nombres de fuentes de agua
        Map<Integer, String> waterSourceMap = ConnectionDB.selectWaterSources()
                .stream().collect(Collectors.toMap(WaterSource::getId, WaterSource::getName));

        // Modificar la columna para mostrar el nombre en lugar del ID
        waterSourceReported.setCellValueFactory(cellData -> {
            Integer id = cellData.getValue().getIdWaterSourceReported();
            String name = waterSourceMap.getOrDefault(id, "Error");
            return new SimpleStringProperty(name);
        });

        userIdColumn.setCellValueFactory(cellData -> {
            Integer waterSourceId = cellData.getValue().getIdWaterSourceReported(); // Obtener el waterSourceId
            Integer userId = ConnectionDB.getUserIdByWaterSourceId(waterSourceId);  // Llamar al método para obtener el userId
            return new SimpleObjectProperty<>(userId != null ? userId : -1);        // Devuelve un SimpleObjectProperty
        });

        data = FXCollections.observableArrayList();
        // Agrega todos los Reports de todos los usuarios
        Vector<Report> reportsList = ConnectionDB.selectReports();
        for (int i = 0; i < reportsList.size(); i++){
            data.addAll(reportsList.get(i));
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

            // Encuentra el index del Report para modificar su status
            Report selectedReport = data.get(selectedIndex);

            // Actualiza la BD con el report con estado 'closed'
            ConnectionDB.updateReportStatus(selectedReport.getId(), "Closed");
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

            // Encuentra el index del Report para modificar su status
            Report selectedReport = data.get(selectedIndex);

            // Actualiza la BD con el report con estado 'closed'
            ConnectionDB.updateReportStatus(selectedReport.getId(), "Investigating");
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

            // Cargar la imagen del logo y aplicarla a la nueva ventana
            Image logo = new Image(getClass().getResource("/images/Octopus.png").toExternalForm());
            newStage.getIcons().add(logo);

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

            // Cargar la imagen del logo y aplicarla a la nueva ventana
            Image logo = new Image(getClass().getResource("/images/Octopus.png").toExternalForm());
            newStage.getIcons().add(logo);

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
        // Verifica si hay una fila seleccionada
        if (selectedIndex >= 0) {
            Report selectedReport = reportsTable.getItems().get(selectedIndex);
            int idWaterSource = selectedReport.getIdWaterSourceReported();
            WaterSource waterSourceFound = ConnectionDB.giveTheWaterSourceHisSensorValues(idWaterSource);

            // Carga la siguiente ventana
            try {
                // Cargar el contenido de la nueva ventana desde el archivo FXML
                FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/gui/view/technicianWaterSources.fxml"));
                Parent root = loader.load();

                // Obtiene el controlador de la nueva ventana y le pasa el nombre del usuario
                TechnicianWaterSourcesController secondaryController = loader.getController();
                secondaryController.setUserFound(userFound);
                secondaryController.setLblHi(userFound.getName());
                secondaryController.initializeManually(waterSourceFound);

                // Obtener la ventana actual (Stage)
                Stage stage = (Stage) btnClearFilters.getScene().getWindow();

                // Start fade-out transition
                JSonController.createTransition(stage, "AquaCheck - Technician User", root).play();
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }

    @FXML
    private void chatList() {
        try {
            // Cargar el contenido de la nueva ventana desde el archivo FXML
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/gui/view/chatList.fxml"));
            Parent root = loader.load();

            // Obtener el controlador de la ventana secundaria
            ChatListController secondaryController = loader.getController();
            secondaryController.setUserFound(userFound);
            secondaryController.initializeManually();

            // Crear un nuevo Stage (ventana)
            Stage newStage = new Stage();
            newStage.setTitle("AquaCheck - Active Chats");
            newStage.setScene(new Scene(root));

            // Cargar la imagen del logo y aplicarla a la nueva ventana
            Image logo = new Image(getClass().getResource("/images/Octopus.png").toExternalForm());
            newStage.getIcons().add(logo);

            // Configurar la ventana como modal (bloquea interacción con otras ventanas)
            newStage.initModality(Modality.APPLICATION_MODAL);

            // Mostrar la ventana encima
            newStage.showAndWait(); // Bloquea hasta que se cierre
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Getters & Setters
    public void setUserFound(User userFound) {this.userFound = userFound;}
}