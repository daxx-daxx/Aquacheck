package model;

import java.sql.Timestamp;

public class Invitation {
    // Atributos
    private final int waterSourceId;
    private final Timestamp timestamp;
    // Métodos
    // Constructor
    public Invitation(int waterSourceId, Timestamp timestamp) {
        this.waterSourceId = waterSourceId;
        this.timestamp = timestamp;
    }

    // Getters & Setters
    public int getWaterSourceId() { return waterSourceId; }
    public Timestamp getTimestamp() { return timestamp; }
}