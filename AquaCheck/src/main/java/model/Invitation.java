package model;

import java.sql.Timestamp;
import java.util.Date;

public class Invitation {
    // Atributos
    private final int senderId;
    private final int receiverId;
    private final String sensorKitId;
    private final Timestamp timestamp;
    private String status; // "Pending", "Accepted", "Declined"

    // Métodos
    // Constructor
    public Invitation(int senderId, int receiverId, String sensorKitId) {
        this.senderId = senderId;
        this.receiverId = receiverId;
        this.sensorKitId = sensorKitId;
        this.timestamp = new Timestamp(new Date().getTime());
        this.status = "Pending";
    }

    // Getters & Setters
    public int getSenderId() { return senderId; }
    public int getReceiverId() { return receiverId; }
    public String getSensorKitId() { return sensorKitId; }
    public Timestamp getTimestamp() { return timestamp; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
}