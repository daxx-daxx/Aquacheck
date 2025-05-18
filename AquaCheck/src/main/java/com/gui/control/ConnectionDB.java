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
    public static User insertUser(String name, String surname, String role, String email, String password, String phone) throws SQLException {
        String sql = "INSERT INTO user(name, surname, role, email, password, phone) VALUES (?, ?, ?, ?, ?, ?)";

        // La consulta que obtendrá el usuario recién insertado
        String selectSql = "SELECT * FROM user WHERE id = LAST_INSERT_ID()";

        try (Connection conn = connectDB();               // Abre la conexión
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {  // Prepara el INSERT con parámetros

            // Asignar parámetros evitando SQL Injection
            pstmt.setString(1, name);
            pstmt.setString(2, surname);
            pstmt.setString(3, role);
            pstmt.setString(4, email);
            pstmt.setString(5, password);
            pstmt.setString(6, phone);

            // Ejecutar la consulta de inserción
            pstmt.executeUpdate();

            // Obtener el ID generado (si la columna ID es autoincremental)
            try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                if (generatedKeys.next()) {
                    int userId = generatedKeys.getInt(1);  // Obtener el ID generado
                    //System.out.println("User inserted with ID: " + userId);

                    // Ahora obtener todos los datos del usuario insertado
                    try (PreparedStatement selectStmt = conn.prepareStatement(selectSql)) {
                        ResultSet rs = selectStmt.executeQuery();
                        if (rs.next()) {
                            // Crear el objeto User con los datos recuperados
                            User insertedUser = new User(
                                    rs.getInt("id"),
                                    rs.getString("name"),
                                    rs.getString("surname"),
                                    rs.getString("role"),
                                    rs.getString("email"),
                                    rs.getString("password"),
                                    rs.getString("phone"),
                                    rs.getTimestamp("timestamp"),
                                    rs.getInt("isVisible")
                            );
                            return insertedUser;
                        }
                    }
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;  // Si algo falla, retornamos null
    }

    public static int insertWaterSource(String name) {
        String sql = "INSERT INTO water_source(name) VALUES (?)";

        try (Connection conn = connectDB();
             PreparedStatement pstmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            // Asignar el parámetro de la consulta
            pstmt.setString(1, name);

            // Ejecutar la consulta
            int rowsAffected = pstmt.executeUpdate();

            // Obtener el ID generado
            if (rowsAffected > 0) {
                try (ResultSet generatedKeys = pstmt.getGeneratedKeys()) {
                    if (generatedKeys.next()) {
                        int generatedId = generatedKeys.getInt(1); // Obtiene el ID autoincremental
                        System.out.println("Water Source inserted successfully! ID: " + generatedId);
                        return generatedId; // Devuelve el ID insertado
                    }
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return -1; // Retorna -1 si no se generó ningún ID (error)
    }

    public static void insertSensorValue(int idWaterSource, double phValue, double turbidityValue, double tdsValue) throws SQLException {
        String sql = "INSERT INTO sensor_value(idWaterSource, phValue, turbidityValue, tdsValue) VALUES (?, ?, ?, ?)";

        // En un try, conn y stmt se cierran automáticamente
        try (Connection conn = connectDB();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {

            // Asignar parámetros evitando SQL Injection
            pstmt.setInt(1, idWaterSource);
            pstmt.setDouble(2, phValue);
            pstmt.setDouble(3, turbidityValue);
            pstmt.setDouble(4, tdsValue);

            // Ejecutar la consulta
            int rowsAffected = pstmt.executeUpdate();

            // Verificar si se insertó correctamente
            if (rowsAffected > 0) {
                System.out.println("Sensor Values inserted successfully!");
            } else {
                System.out.println("Failed to insert sensor values.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // relationWithWaterSource: 0 = Owner, 1 = Invited, 2 = Visitor, 3 = Rejected Invitation, 4 = Eliminated by owner or ws
    public static void insertViews(int idUser, int idWaterSource, int relationWithWaterSource) throws SQLException {
        String sql = "INSERT INTO views(idUser, idWaterSource, relationWithWaterSource) VALUES ('" +
                idUser + "', '" + idWaterSource + "', '" + relationWithWaterSource + "');";

        // En un try, conn y stmt se cierran automáticamente
        try (Connection conn = connectDB();             // Abre la conexión
             Statement stmt = conn.createStatement()) { // Crea el Statement dentro del try

            stmt.executeUpdate(sql);
            //System.out.println("Views inserted successfully!");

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
                //System.out.println("Report inserted successfully!");
            } else {
                System.out.println("Failed to insert report.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static Timestamp insertChat(int idSender, int idReceiver, String msg) {
        String sqlInsert = "INSERT INTO chat(idSender, idReceiver, msg) VALUES (?, ?, ?)";
        String sqlSelect = "SELECT timestamp FROM chat WHERE idSender = ? AND idReceiver = ? AND msg = ? ORDER BY timestamp DESC LIMIT 1";

        try (Connection conn = connectDB();
             PreparedStatement pstmtInsert = conn.prepareStatement(sqlInsert, Statement.RETURN_GENERATED_KEYS);
             PreparedStatement pstmtSelect = conn.prepareStatement(sqlSelect)) {

            // Asignar parámetros para la inserción
            pstmtInsert.setInt(1, idSender);
            pstmtInsert.setInt(2, idReceiver);
            pstmtInsert.setString(3, msg);

            // Ejecutar la inserción
            int rowsAffected = pstmtInsert.executeUpdate();

            // Verificar si se insertó correctamente
            if (rowsAffected > 0) {
                // Recuperar el Timestamp usando el idSender, idReceiver y msg
                pstmtSelect.setInt(1, idSender);
                pstmtSelect.setInt(2, idReceiver);
                pstmtSelect.setString(3, msg);

                try (ResultSet rs = pstmtSelect.executeQuery()) {
                    if (rs.next()) {
                        Timestamp timestamp = rs.getTimestamp("timestamp");
                        return timestamp;
                    }
                }

            } else {
                System.out.println("Failed to insert chat.");
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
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
                Timestamp timestamp = rs.getTimestamp("timestamp");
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
                Timestamp timestamp = rs.getTimestamp("timestamp");
                int isVisible = rs.getInt("isVisible");

                if (isVisible == 0) {
                    //System.out.println(name);
                    waterSourcesList.add(new WaterSource(id, name, timestamp, isVisible));
                }
            }

            return waterSourcesList;

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public static Vector<SensorsValues> selectSensorValues() {
        String sql = "SELECT * FROM sensor_value";
        Vector<SensorsValues> sensorsValuesList = new Vector<SensorsValues>();

        try (Connection conn = connectDB();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            // Iterar sobre los resultados
            while (rs.next()) {
                int id = rs.getInt("id");
                int idWaterSource = rs.getInt("idWaterSource");
                double phValue = rs.getDouble("phValue");
                double turbidityValue = rs.getDouble("turbidityValue");
                double tdsValue = rs.getDouble("tdsValue");
                Timestamp timestamp = rs.getTimestamp("timestamp");

                sensorsValuesList.add(new SensorsValues(id, idWaterSource, phValue, turbidityValue, tdsValue, timestamp));
            }

            return sensorsValuesList;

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
                Timestamp invitationTimestamp = rs.getTimestamp("invitationTimestamp");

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
                Timestamp timestamp = rs.getTimestamp("timestamp");
                int isVisible = rs.getInt("isVisible");

                reportsList.add(new Report(id, idWaterSource, name, category, status, department, note, timestamp, isVisible));
            }

            return reportsList;

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public static Vector<Chat> selectChats(int idUser) {
        String sql = "SELECT * FROM chat WHERE idSender = ? OR idReceiver = ? ORDER BY timestamp ASC";
        Vector<Chat> chatsList = new Vector<>();

        try (Connection conn = connectDB();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            // Establecer parámetros
            stmt.setInt(1, idUser);
            stmt.setInt(2, idUser);

            ResultSet rs = stmt.executeQuery();

            // Iterar sobre los resultados
            while (rs.next()) {
                int idSender = rs.getInt("idSender");
                int idReceiver = rs.getInt("idReceiver");
                String msg = rs.getString("msg");
                Timestamp timestamp = rs.getTimestamp("timestamp");

                chatsList.add(new Chat(idSender, idReceiver, msg, timestamp));
            }

            return chatsList;

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public static Vector<Chat> selectChatForTechs(int idUser) {
        String sql = """
            SELECT 
                c.idSender,
                c.idReceiver,
                c.msg AS lastMsg,
                c.timestamp AS lastTimestamp
            FROM chat c
            JOIN user u ON u.id = CASE WHEN c.idSender = ? THEN c.idReceiver ELSE c.idSender END
            WHERE c.timestamp = (
                SELECT MAX(timestamp)
                FROM chat c2
                WHERE (c2.idSender = ? AND c2.idReceiver = u.id) OR (c2.idSender = u.id AND c2.idReceiver = ?)
            )
            ORDER BY c.timestamp DESC
        """;

        Vector<Chat> chats = new Vector<>();

        try (Connection conn = connectDB();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, idUser);
            stmt.setInt(2, idUser);
            stmt.setInt(3, idUser);

            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                int senderId = rs.getInt("idSender");
                int receiverId = rs.getInt("idReceiver");
                String lastMsg = rs.getString("lastMsg");
                Timestamp lastTimestamp = rs.getTimestamp("lastTimestamp");

                chats.add(new Chat(senderId, receiverId, lastMsg, lastTimestamp));
            }

            return chats;

        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;
    }

    public static Vector<Chat> selectNewMessages(int userId, Timestamp lastTime) {
        Vector<Chat> newChats = new Vector<>();

        String sql = "SELECT * FROM chat " +
                "WHERE (idSender = ? OR idReceiver = ?) " +
                "AND timestamp > ? " +
                "ORDER BY timestamp ASC";

        try (Connection conn = connectDB();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);
            stmt.setInt(2, userId);
            stmt.setTimestamp(3, lastTime);

            ResultSet rs = stmt.executeQuery();
            while (rs.next()) {
                int senderId = rs.getInt("idSender");
                int receiverId = rs.getInt("idReceiver");
                String msg = rs.getString("msg");
                Timestamp timestamp = rs.getTimestamp("timestamp");

                Chat chat = new Chat(senderId, receiverId, msg, timestamp);
                newChats.add(chat);
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }

        return newChats;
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
                //System.out.println("Role updated successfully!");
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
                //System.out.println("Password updated successfully!");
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
                //System.out.println("Relation with Water Source updated successfully!");
            } else {
                System.out.println("No user found with the given ID.");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // Método utilizado para 'settings'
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
                //System.out.println("User data updated successfully!");
            } else {
                System.out.println("No user found with the given ID.");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void updateReportStatus(int id, String newStatus) {
        // Consulta SQL para actualizar el status
        String sql = "UPDATE report SET status = ? WHERE id = ?";

        // En un try, conn y stmt se cierran automáticamente
        try (Connection conn = connectDB();                             // Abre la conexión
             PreparedStatement pstmt = conn.prepareStatement(sql)) {    // Usa PreparedStatement para evitar SQL Injection

            // Establece los parámetros en la consulta
            pstmt.setString(1, newStatus);
            pstmt.setInt(2, id);          // Establece el ID del report

            // Ejecuta la actualización
            int rowsAffected = pstmt.executeUpdate();

            if (rowsAffected > 0) {
                //System.out.println("Report status updated successfully!");
            } else {
                System.out.println("Error.");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    // 0 = is Visible, 1 = is NOT Visible
    public static void updateWaterSourceIsVisible(int waterSourceId, int newValue) {
        // Consulta SQL para actualizar isVisible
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
                //System.out.println("WaterSource isVisible updated successfully!");
            } else {
                System.out.println("Error.");
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    public static void updateReportIsVisible(int idReport, int newValue) {
        // Consulta SQL para actualizar el isVisible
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
                //System.out.println("Report isVisible updated successfully!");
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
                //System.out.println("Water Source with ID " + id + " deleted successfully.");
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
                //System.out.println("User with ID " + idUser + " and Water Source with ID " + idWaterSource + " deleted successfully.");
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
        Vector<SensorsValues> sensorsValuesList = selectSensorValues();

        userFound.setResetOwnedWaterSources();

        for (int i = 0; i < viewsList.size(); i++) {
            // Encuentras los IDs de los Water Sources
            if (viewsList.get(i).getIdUser() == userFound.getId() && viewsList.get(i).getRelationWithWaterSource() == 0) {
                // Buscar el Water Source
                for (int j = 0; j < waterSourcesList.size(); j++) {
                    if (waterSourcesList.get(j).getId() == viewsList.get(i).getIdWaterSource()) {
                        userFound.getOwnedSensorsKits().add(new SensorKit(waterSourcesList.get(j).getId(), waterSourcesList.get(j).getName()));
                    }
                }
            }
        }

        // Agrega los Sensor Values a cada uno de sus Water Sources
        for (int i = 0; i < userFound.getOwnedSensorsKits().size(); i++) {
            for (int j = 0; j < sensorsValuesList.size(); j++) {
                if (userFound.getOwnedSensorsKits().get(i).getId() == sensorsValuesList.get(j).getIdWaterSource()) {
                    userFound.getOwnedSensorsKits().get(i).getSensorsValues().add(new SensorsValues(sensorsValuesList.get(j)));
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

        userFound.setResetReportList();

        // Water Sources IDs
        for (int i = 0; i < viewsList.size(); i++) {
            // Comprueba que la fuente de agua tenga el ID del usuario y que propia de este
            if (viewsList.get(i).getIdUser() == userFound.getId() && viewsList.get(i).getRelationWithWaterSource() == 0) {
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

    public static User giveHimHisVisibleWaterSources(User userFound) {
        Vector<View> viewsList = selectViews();
        Vector<WaterSource> waterSourcesList = selectWaterSources();
        Vector<SensorsValues> sensorsValuesList = selectSensorValues();

        userFound.setResetVisibleWaterSources();

        for (int i = 0; i < viewsList.size(); i++) {
            if (viewsList.get(i).getIdUser() == userFound.getId() && viewsList.get(i).getRelationWithWaterSource() == 2) {
                // Buscar el Water Source
                for (int j = 0; j < waterSourcesList.size(); j++) {
                    if (waterSourcesList.get(j).getId() == viewsList.get(i).getIdWaterSource()) {
                        userFound.getVisibleSensorsKits().add(new SensorKit(waterSourcesList.get(j).getId(), waterSourcesList.get(j).getName()));
                    }
                }
            }
        }

        // Agrega los Sensor Values a cada uno de sus Visible Water Sources
        for (int i = 0; i < userFound.getVisibleSensorsKits().size(); i++) {
            for (int j = 0; j < sensorsValuesList.size(); j++) {
                if (userFound.getVisibleSensorsKits().get(i).getId() == sensorsValuesList.get(j).getIdWaterSource()) {
                    userFound.getVisibleSensorsKits().get(i).getSensorsValues().add(new SensorsValues(sensorsValuesList.get(j)));
                }
            }
        }

        return userFound;
    }

    public static SensorKit giveTheWaterSourceHisVisitorsUsers(SensorKit waterSource) {
        Vector<View> viewsList = selectViews();
        Vector<User> usersList = selectUsers();

        for (int i = 0; i < viewsList.size(); i++) {
            if (viewsList.get(i).getRelationWithWaterSource() == 2 && viewsList.get(i).getIdWaterSource() == waterSource.getId()) {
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

    public static WaterSource giveTheWaterSourceHisSensorValues(int idWaterSource) {
        Vector<WaterSource> waterSourcesList = selectWaterSources();
        Vector<SensorsValues> sensorsValuesList = selectSensorValues();
        WaterSource waterSourceFound = null;

        // Encuentra la Water Source
        int i = 0;
        do {
            if (waterSourcesList.get(i).getId() == idWaterSource) {
                waterSourceFound = waterSourcesList.get(i);
                break;
            }
            i++;
        } while (i < waterSourcesList.size());

        // Encuentra los Sensor Values del Water Source
        for (i = 0; i < sensorsValuesList.size(); i++) {
            if (sensorsValuesList.get(i).getIdWaterSource() == waterSourceFound.getId()) {
                waterSourceFound.getSensorsValues().add(new SensorsValues(sensorsValuesList.get(i)));
            }
        }

        return waterSourceFound;
    }

    // Para la tabla del technician
    public static Integer getUserIdByWaterSourceId(int waterSourceId) {
        String sql = "SELECT idUser FROM views WHERE idWaterSource = ? AND relationWithWaterSource = 0";

        try (Connection conn = connectDB(); PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setInt(1, waterSourceId);

            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getInt("idUser");  // Retorna el idUser encontrado
                }
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
        return null;  // Retorna null si no se encuentra el userId
    }
}