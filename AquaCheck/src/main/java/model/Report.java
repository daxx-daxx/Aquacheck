package model;

import java.sql.Timestamp;
import java.util.Date;

public class Report {
    // Atributos
    private final int id;

    private final String name;

    private final String sensorKitReported;

    private final int userId;

    private String status;  // [Open, Investigating, Resolved, Closed]

    private final Timestamp timestamp;

    private final String department;

    private final String category;

    private final String note;

    private Boolean selected;

    // Métodos
    // Constructor
    public Report(int id, String name, String sensorKitReported, int userId, String status, String department, String category, String note){
        this.id = id;
        this.name = name;
        this.sensorKitReported = sensorKitReported;
        this.userId = userId;
        this.status = status;
        this.timestamp = new Timestamp(new Date().getTime());
        this.department = department;
        this.category = category;
        this.note = note;
        this.selected = (false);
    }

    // Getters & Setters
    public int getId() {return id;}
    public String getName() {return name;}
    public String getSensorKitReported() {return sensorKitReported;}
    public int getUserId() {return userId;}
    public String getStatus() {return status;}
    public Timestamp getTimestamp() {return timestamp;}
    public String getDepartment() {return department;}
    public String getCategory() {return category;}
    public String getNote() {return note;}
    public boolean getSelected() {return selected;}

    public void setSelected(boolean newSelected) {this.selected = newSelected;}
}