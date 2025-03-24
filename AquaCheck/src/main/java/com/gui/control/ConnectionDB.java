package com.gui.control;

import model.*;

import java.sql.*;
import java.util.Vector;

public class ConnectionDB {
    // Atributos
    // Datos BD Local
    //private static final String user = "root";
    //private static final String password = "";

    // Datos BD Online
    private static final String user = "pii2_AquaCheck";
    private static final String password = "aquaticpassword";

    // Métodos
    // Constructor
    public static Connection connectDB() {
        try {
            //STEP 1: Register JDBC driver
            Class.forName("org.mariadb.jdbc.Driver");

            //STEP 2: Open a connection
            //System.out.println("Connecting to a selected database...");
            /*
            // Conexión BD Local
            Connection conn = DriverManager.getConnection(
                    "jdbc:mariadb://127.0.0.1/aquacheckdb", user, password);
            */

            // Conexión BD Online
            Connection conn = DriverManager.getConnection(
                    "jdbc:mariadb://195.235.211.197/pii2_AquaCheck", user, password);
            return conn;

        } catch (SQLException | ClassNotFoundException e) {
            e.printStackTrace();
            return null; // Devuelve null si hay un error
        }
    }

    // INSERT
    public static void insertUser(String name, String surname, String role, String email, String password, String phone) throws SQLException {
        String sql = "INSERT INTO user(name, surname, role, email, password, phone) VALUES ('" +
                name + "', '" + surname + "', '" + role + "', '" + email + "', '" + password + "', '" + phone + "');";

        // En un try, conn y stmt se cierran automáticamente
        try (Connection conn = connectDB();             // Abre la conexión
             Statement stmt = conn.createStatement()) { // Crea el Statement dentro del try

            stmt.executeUpdate(sql);
            System.out.println("User inserted successfully!");

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static int insertWaterSource(String name, double phValue, double turbidityValue, double tdsValue) throws SQLException {
        String sql = "INSERT INTO water_source(name, phValue, turbidityValue, tdsValue) VALUES ('" +
                name + "', '" + phValue + "', '" + turbidityValue + "', '" + tdsValue + "');";

        // En un try, conn y stmt se cierran automáticamente
        try (Connection conn = connectDB();
             Statement stmt = conn.createStatement()) {

            stmt.executeUpdate(sql, Statement.RETURN_GENERATED_KEYS);
            try (ResultSet generatedKeys = stmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    int generatedId = generatedKeys.getInt(1); // Obtiene el ID autoincremental
                    System.out.println("Water Source inserted successfully! ID: " + generatedId);
                    return generatedId; // Devuelve el ID insertado
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return -1; // Retorna -1 si no se generó ningún ID (error)
    }

    public static void insertViews(int idUser, int idWaterSource, int relationWithWaterSource) throws SQLException {
        String sql = "INSERT INTO views(idUser, idWaterSource, relationWithWaterSource) VALUES ('" +
                idUser + "', '" + idWaterSource + "', '" + relationWithWaterSource + "');";

        // En un try, conn y stmt se cierran automáticamente
        try (Connection conn = connectDB();             // Abre la conexión
             Statement stmt = conn.createStatement()) { // Crea el Statement dentro del try

            stmt.executeUpdate(sql);
            System.out.println("Views inserted successfully!");

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void insertReport(int idWaterSource, String name, String category, String status, String department, String note) throws SQLException {
        String sql = "INSERT INTO report(idWaterSource, name, category, status, department, note) VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = connectDB();              // Abre la conexión
             PreparedStatement pstmt = conn.prepareStatement(sql)) { // Usa PreparedStatement

            // Asignar parámetros evitando SQL Injection
            pstmt.setInt(1, idWaterSource);
            pstmt.setString(2, name);
            pstmt.setString(3, category);
            pstmt.setString(4, status);
            pstmt.setString(5, department);
            pstmt.setString(6, note);

            // Ejecutar la consulta
            int rowsAffected = pstmt.executeUpdate();

            // Verificar si se insertó correctamente
            if (rowsAffected > 0) {
                System.out.println("Report inserted successfully!");
            } else {
                System.out.println("Failed to insert report.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // SELECT
    public static Vector<User> selectUsers() {
        String sql = "SELECT * FROM user";
        Vector<User> usersList = new Vector<User>();

        try (Connection conn = connectDB();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            // Iterar sobre los resultados
            while (rs.next()) {
                int id = rs.getInt("id");
                String name = rs.getString("name");
                String surname = rs.getString("surname");
                String role = rs.getString("role");
                String email = rs.getString("email");
                String password = rs.getString("password");
                String phone = rs.getString("phone");
                String timestamp = rs.getString("timestamp");
                int isVisible = rs.getInt("isVisible");

                if (isVisible == 0) {
                    usersList.add(new User(id, name, surname, role, email, password, phone, timestamp, isVisible));
                }
            }

            return usersList;

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public static Vector<WaterSource> selectWaterSources() {
        String sql = "SELECT * FROM water_source";
        Vector<WaterSource> waterSourcesList = new Vector<WaterSource>();

        try (Connection conn = connectDB();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            // Iterar sobre los resultados
            while (rs.next()) {
                int id = rs.getInt("id");
                String name = rs.getString("name");
                double phValue = rs.getDouble("phValue");
                double turbidityValue = rs.getDouble("turbidityValue");
                double tdsValue = rs.getDouble("tdsValue");
                String timestamp = rs.getString("timestamp");
                int isVisible = rs.getInt("isVisible");

                if (isVisible == 0) {
                    waterSourcesList.add(new WaterSource(id, name, phValue, turbidityValue, tdsValue, timestamp, isVisible));
                }
            }

            return waterSourcesList;

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public static Vector<View> selectViews() {
        String sql = "SELECT * FROM views";
        Vector<View> viewsList = new Vector<View>();

        try (Connection conn = connectDB();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            // Iterar sobre los resultados
            while (rs.next()) {
                int idUser = rs.getInt("idUser");
                int idWaterSource = rs.getInt("idWaterSource");
                int relationWithWaterSource = rs.getInt("relationWithWaterSource");
                String invitationTimestamp = rs.getString("invitationTimestamp");

                viewsList.add(new View(idUser, idWaterSource, relationWithWaterSource, invitationTimestamp));
            }

            return viewsList;

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public static Vector<Report> selectReports() {
        String sql = "SELECT * FROM report";
        Vector<Report> reportsList = new Vector<Report>();

        try (Connection conn = connectDB();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            // Iterar sobre los resultados
            while (rs.next()) {
                int id = rs.getInt("id");
                int idWaterSource = rs.getInt("idWaterSource");
                String name = rs.getString("name");
                String category = rs.getString("category");
                String status = rs.getString("status");
                String department = rs.getString("department");
                String note = rs.getString("note");
                String timestamp = rs.getString("timestamp");
                int isVisible = rs.getInt("isVisible");

                reportsList.add(new Report(id, idWaterSource, name, category, status, department, note, timestamp, isVisible));
            }

            return reportsList;

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    // UPDATE
    public static void updateRole(int id, String newRole) throws SQLException {
        // Consulta SQL para actualizar el rol
        String sql = "UPDATE user SET role = ? WHERE id = ?";

        // En un try, conn y stmt se cierran automáticamente
        try (Connection conn = connectDB();             // Abre la conexión
             PreparedStatement pstmt = conn.prepareStatement(sql)) { // Usa PreparedStatement para evitar SQL Injection

            // Establece los parámetros en la consulta
            pstmt.setString(1, newRole);  // Establece el nuevo rol
            pstmt.setInt(2, id);          // Establece el ID del usuario

            // Ejecuta la actualización
            int rowsAffected = pstmt.executeUpdate();

            if (rowsAffected > 0) {
                System.out.println("Role updated successfully!");
            } else {
                System.out.println("No user found with the given ID.");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void updatePassword(int id, String newPassword) throws SQLException {
        // Consulta SQL para actualizar el rol
        String sql = "UPDATE user SET password = ? WHERE id = ?";

        // En un try, conn y stmt se cierran automáticamente
        try (Connection conn = connectDB();             // Abre la conexión
             PreparedStatement pstmt = conn.prepareStatement(sql)) { // Usa PreparedStatement para evitar SQL Injection

            // Establece los parámetros en la consulta
            pstmt.setString(1, newPassword);  // Establece nueva contraseña
            pstmt.setInt(2, id);              // Establece el ID del usuario

            // Ejecuta la actualización
            int rowsAffected = pstmt.executeUpdate();

            if (rowsAffected > 0) {
                System.out.println("Password updated successfully!");
            } else {
                System.out.println("No user found with the given ID.");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // relationWithWaterSource: 0 = Owner, 1 = Invited, 2 = Visitor, 3 = Rejected Invitation, 4 = Eliminated by owner or ws
    public static void updateRelationWithWaterSource(int idUser, int idWaterSource, int newRelationWithWaterSource) throws SQLException {
        // Consulta SQL para actualizar el rol
        String sql = "UPDATE views SET relationWithWaterSource = ? WHERE idUser = ? AND idWaterSource = ?";

        // En un try, conn y stmt se cierran automáticamente
        try (Connection conn = connectDB();             // Abre la conexión
             PreparedStatement pstmt = conn.prepareStatement(sql)) { // Usa PreparedStatement para evitar SQL Injection

            // Establece los parámetros en la consulta
            pstmt.setInt(1, newRelationWithWaterSource);
            pstmt.setInt(2, idUser);
            pstmt.setInt(3, idWaterSource);

            // Ejecuta la actualización
            int rowsAffected = pstmt.executeUpdate();

            if (rowsAffected > 0) {
                System.out.println("Relation with Water Source updated successfully!");
            } else {
                System.out.println("No user found with the given ID.");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void updateEntireUser(int id, User userFound) {
        // Consulta SQL para actualizar el rol
        String sql = "UPDATE user SET name = ?, surname = ?, email = ?, password = ?, phone = ? WHERE id = ?";

        // En un try, conn y stmt se cierran automáticamente
        try (Connection conn = connectDB();             // Abre la conexión
             PreparedStatement pstmt = conn.prepareStatement(sql)) { // Usa PreparedStatement para evitar SQL Injection

            // Establece los parámetros en la consulta
            pstmt.setString(1, userFound.getName());
            pstmt.setString(2, userFound.getSurname());
            pstmt.setString(3, userFound.getEmail());
            pstmt.setString(4, userFound.getPassword());
            pstmt.setString(5, userFound.getPhone());

            pstmt.setInt(6, id);

            // Ejecuta la actualización
            int rowsAffected = pstmt.executeUpdate();

            if (rowsAffected > 0) {
                System.out.println("User data updated successfully!");
            } else {
                System.out.println("No user found with the given ID.");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // 0 = is Visible, 1 = is NOT Visible
    public static void updateWaterSourceIsVisible(int waterSourceId, int newValue) {
        // Consulta SQL para actualizar el rol
        String sql = "UPDATE water_source SET isVisible = ? WHERE id = ?";

        // En un try, conn y stmt se cierran automáticamente
        try (Connection conn = connectDB();             // Abre la conexión
             PreparedStatement pstmt = conn.prepareStatement(sql)) { // Usa PreparedStatement para evitar SQL Injection

            // Establece los parámetros en la consulta
            pstmt.setInt(1, newValue);
            pstmt.setInt(2, waterSourceId);          // Establece el ID del water source

            // Ejecuta la actualización
            int rowsAffected = pstmt.executeUpdate();

            if (rowsAffected > 0) {
                System.out.println("WaterSource isVisible updated successfully!");
            } else {
                System.out.println("Error.");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void updateReportIsVisible(int idReport, int newValue) {
        // Consulta SQL para actualizar el rol
        String sql = "UPDATE report SET isVisible = ? WHERE id = ?";

        // En un try, conn y stmt se cierran automáticamente
        try (Connection conn = connectDB();             // Abre la conexión
             PreparedStatement pstmt = conn.prepareStatement(sql)) { // Usa PreparedStatement para evitar SQL Injection

            // Establece los parámetros en la consulta
            pstmt.setInt(1, newValue);
            pstmt.setInt(2, idReport);          // Establece el ID del report

            // Ejecuta la actualización
            int rowsAffected = pstmt.executeUpdate();

            if (rowsAffected > 0) {
                System.out.println("Report isVisible updated successfully!");
            } else {
                System.out.println("Error.");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // DELETE
    public static void deleteWaterSource(int id) {
        String sql = "DELETE FROM water_source WHERE id = ?";

        try (Connection conn = connectDB();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, id);        // Asigna el ID al parámetro ?
            int rowsAffected = pstmt.executeUpdate(); // Ejecuta la eliminación

            if (rowsAffected > 0) {
                System.out.println("Water Source with ID " + id + " deleted successfully.");
            } else {
                System.out.println("No Water Source found with ID " + id);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void deleteView(int idUser, int idWaterSource) {
        String sql = "DELETE FROM views WHERE idUser = ? AND idWaterSource = ?";

        try (Connection conn = connectDB();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            pstmt.setInt(1, idUser);        // Asigna el ID al parámetro ?
            pstmt.setInt(2, idWaterSource);
            int rowsAffected = pstmt.executeUpdate(); // Ejecuta la eliminación

            if (rowsAffected > 0) {
                System.out.println("User with ID " + idUser + " and Water Source with ID " + idWaterSource + " deleted successfully.");
            } else {
                System.out.println("IDs not found");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // EXTRA
    public static User giveHimHisWaterSources(User userFound) {
        Vector<View> viewsList = selectViews();
        Vector<WaterSource> waterSourcesList = selectWaterSources();

        for (int i = 0; i < viewsList.size(); i++) {
            if (viewsList.get(i).getIdUser() == userFound.getId() && viewsList.get(i).getRelationWithWaterSource() == 0) {
                // Buscar el Water Source
                for (int j = 0; j < waterSourcesList.size(); j++) {
                    if (waterSourcesList.get(j).getId() == viewsList.get(i).getIdWaterSource()) {
                        userFound.getOwnedSensorsKits().add(new SensorKit(waterSourcesList.get(j).getId(), waterSourcesList.get(j).getName()));
                    }
                }
            }
        }

        return userFound;
    }

    public static User giveHimHisInvitations(User userFound) {
        Vector<View> viewsList = selectViews();
        userFound.setResetPendingInvitations();

        for (int i = 0; i < viewsList.size(); i++) {
            if (viewsList.get(i).getIdUser() == userFound.getId() && viewsList.get(i).getRelationWithWaterSource() == 1) {
                // Buscar el Water Source
                userFound.getPendingInvitations().add(new Invitation(viewsList.get(i).getIdWaterSource(), viewsList.get(i).getTimestamp()));
            }
        }

        return userFound;
    }

    public static User giveHimHisReports(User userFound) {
        Vector<Report> reportsList = selectReports();
        Vector<View> viewsList = selectViews();

        // Water Sources IDs
        for (int i = 0; i < viewsList.size(); i++) {
            if (viewsList.get(i).getIdUser() == userFound.getId()) {
                // Reports found by Water Source ID
                int j = 0;
                do {
                    if (reportsList.get(j).getIdWaterSourceReported() == viewsList.get(i).getIdWaterSource() && reportsList.get(j).getIsVisible() == 0) {
                        userFound.getReportList().add(reportsList.get(j));
                    }
                    j++;
                } while (j < reportsList.size());
            }
        }

        return userFound;
    }

    public static SensorKit giveTheWaterSourceHisVisitorsUsers(SensorKit waterSource) {
        Vector<View> viewsList = selectViews();
        Vector<User> usersList = selectUsers();

        for (int i = 0; i < viewsList.size(); i++) {
            if (viewsList.get(i).getRelationWithWaterSource() == 2) {
                int j = 0;
                do {
                    if (usersList.get(j).getId() == viewsList.get(i).getIdUser()) {
                        waterSource.getUsersEmailWithVisibleAcces().add(usersList.get(j).getEmail());
                    }
                    j++;
                } while (j < usersList.size());
            }
        }

        return waterSource;
    }
}