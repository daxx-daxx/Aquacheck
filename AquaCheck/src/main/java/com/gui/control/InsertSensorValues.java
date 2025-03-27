package com.gui.control;

import java.sql.SQLException;

// Ph:          0 - 14
// Turbidity:   0 - 5 NTU
// TDS:         0 - 1200 mg/L
public class InsertSensorValues {
    public static void insertSomeValues() throws SQLException {
        ConnectionDB.insertSensorValue(7, 12, 4.3, 724);
    }
}

/*
//===
        try {
                InsertSensorValues.insertSomeValues();
        } catch (SQLException e){}
//===
*/