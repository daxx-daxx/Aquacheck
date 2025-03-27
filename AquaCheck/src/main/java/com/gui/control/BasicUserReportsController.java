package com.gui.control;

import de.jensd.fx.glyphs.fontawesome.FontAwesomeIcon;
import javafx.beans.property.SimpleStringProperty;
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
import java.util.stream.Collectors;

public class BasicUserReportsController {
    // Atributos
    @FXML
    private Button btnDeleteSelected;

    @FXML
    private StackPane notifications;

    @FXML
    private StackPane notificationsBell;

    @FXML
    private FontAwesomeIcon configurationPane;

    @FXML
    private StackPane profilePane;

    @FXML
    private Label notificationsNumber;

    @FXML
    private TextField txtFieldSearch;

    @FXML
    private TableView<Report> reportsTable;

    @FXML
    private TableColumn<Report, String> nameColumn;

    @FXML
    private TableColumn<Report, String> waterSourceColumn;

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

    private User userFound;

    // Métodos
    public void initializeManually() {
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

        // ================= TABLA =====================================================================
        // Configurar los ComboBox
        cbStatus.getItems().addAll("All Status" , "Open", "Investigating", "Closed");
        cbCategories.getItems().addAll("All Categories" , "Ph Analysis", "Turbidity Analysis", "TDS Analysis", "Calibration", "Data Trends", "Sensor Issues", "Contamination Alert");
        cbDepartments.getItems().addAll("All Departments" , "Water Quality", "Maintenance", "Analysis", "Emergency Response");

        // Configura las columnas de la tabla (s: nombreAtributoReport)
        nameColumn.setCellValueFactory(new PropertyValueFactory<>("name"));
        waterSourceColumn.setCellValueFactory(new PropertyValueFactory<>("idWaterSourceReported"));
        statusColumn.setCellValueFactory(new PropertyValueFactory<>("status"));
        dateColumn.setCellValueFactory(new PropertyValueFactory<>("timestamp"));
        departmentColumn.setCellValueFactory(new PropertyValueFactory<>("department"));
        categotyColumn.setCellValueFactory(new PropertyValueFactory<>("category"));
        noteColumn.setCellValueFactory(new PropertyValueFactory<>("note"));

        // Mapeo de IDs a nombres de fuentes de agua
        Map<Integer, String> waterSourceMap = ConnectionDB.selectWaterSources()
                .stream().collect(Collectors.toMap(WaterSource::getId, WaterSource::getName));

        // Modificar la columna para mostrar el nombre en lugar del ID
        waterSourceColumn.setCellValueFactory(cellData -> {
            Integer id = cellData.getValue().getIdWaterSourceReported();
            String name = waterSourceMap.getOrDefault(id, "Error");
            return new SimpleStringProperty(name);
        });

        data = FXCollections.observableArrayList();
        // Agrega todos los Reports del usuario
        data.addAll(userFound.getReportList());

        reportsTable.setItems(data);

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

    public void initialize() {
        // Cambia el cursor a la mano cuando estas encima de los iconos
        notificationsBell.setOnMouseEntered(event -> notificationsBell.setCursor(Cursor.HAND));
        configurationPane.setOnMouseEntered(event -> configurationPane.setCursor(Cursor.HAND));
        profilePane.setOnMouseEntered(event -> profilePane.setCursor(Cursor.HAND));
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
            // Actualiza el BD poniendo isVisible = 1 en el Report
            ConnectionDB.updateReportIsVisible(data.get(selectedIndex).getId(), 1);

            data.remove(selectedIndex);
            reportsTable.setItems(data);

            // Actualiza el Label de cuantas filas hay o reportes
            if (data.size() == 1) {lblnReports.setText(data.size() + " Report");}
            else {lblnReports.setText(data.size() + " Reports");}
        }
    }

    @FXML
    public void viewMyDashboard() {
        // Carga la siguiente ventana
        try {
            // Cargar el contenido de la nueva ventana desde el archivo FXML
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/gui/view/basicUser.fxml"));
            Parent root = loader.load();

            // Obtiene el controlador de la nueva ventana y le pasa el nombre del usuario
            BasicUserController controller = loader.getController();
            controller.setUserFound(userFound);
            controller.setLblHi(userFound.getName());
            controller.initializeManually();

            // Obtener la ventana actual (Stage)
            Stage stage = (Stage) btnDeleteSelected.getScene().getWindow();

            // Start fade-out transition
            JSonController.createTransition(stage, "AquaCheck - Basic User", root).play();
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
            controller.setUserFound(userFound);
            controller.setLblHi(userFound.getName());
            controller.initializeManually();

            // Obtener la ventana actual (Stage)
            Stage stage = (Stage) btnDeleteSelected.getScene().getWindow();

            // Start fade-out transition
            JSonController.createTransition(stage, "AquaCheck - Basic User", root).play();
        } catch (Exception e) {
            e.printStackTrace();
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

            // Cargar la imagen del logo y aplicarla a la nueva ventana
            Image logo = new Image(getClass().getResource("/images/Octopus.png").toExternalForm());
            newStage.getIcons().add(logo);

            // Configurar la ventana como modal (bloquea interacción con otras ventanas)
            newStage.initModality(Modality.APPLICATION_MODAL);

            // Mostrar la ventana encima
            newStage.showAndWait(); // Bloquea hasta que se cierre

            accepted = secondaryController.getAccepted();
        } catch (Exception e) {
            e.printStackTrace();
        }

        userFound = ConnectionDB.giveHimHisInvitations(userFound);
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
                controller.setUserFound(userFound);
                controller.setLblHi(userFound.getName());
                controller.initializeManually();

                // Obtener la ventana actual (Stage)
                Stage stage = (Stage) btnDeleteSelected.getScene().getWindow();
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
        if (clickedBtn){JSonController.openNewWindow("AquaCheck - Log In","/com/gui/view/login.fxml", btnDeleteSelected);}
    }

    // Getters & Setters
    public void setUserFound(User newUserFound) {userFound = newUserFound;}
}