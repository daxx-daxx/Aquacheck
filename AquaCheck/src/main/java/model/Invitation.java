package model;

public class Invitation {
    // Atributos
    private final int waterSourceId;
    private final String timestamp;
    // Métodos
    // Constructor
    public Invitation(int waterSourceId, String timestamp) {
        this.waterSourceId = waterSourceId;
        this.timestamp = timestamp;
    }

    // Getters & Setters
    public int getWaterSourceId() { return waterSourceId; }
    public String getTimestamp() { return timestamp; }
}