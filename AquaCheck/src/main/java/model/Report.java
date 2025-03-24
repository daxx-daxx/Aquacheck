package model;

import java.sql.Timestamp;
import java.util.Date;

public class Report {
    // Atributos
    private final int id;

    private final int idWaterSourceReported;

    private final String name;

    private final String category;

    private String status;  // [Open, Investigating, Resolved, Closed]

    private final String department;

    private final String note;

    private String timestamp = "Error";

    private int isVisible = 0;

    // Métodos
    // Constructor
    public Report(int id, int idWaterSourceReported, String name, String category, String status, String department, String note, String timestamp, int isVisible) {
        this.id = id;
        this.idWaterSourceReported = idWaterSourceReported;
        this.name = name;
        this.category = category;
        this.status = status;
        this.department = department;
        this.note = note;
        this.timestamp = timestamp;
        this.isVisible = isVisible;
    }
    public Report(int id, int idWaterSourceReported, String name, String category, String status, String department, String note) {
        this.id = id;
        this.idWaterSourceReported = idWaterSourceReported;
        this.name = name;
        this.category = category;
        this.status = status;
        this.department = department;
        this.note = note;
    }

    // Getters & Setters
    public int getId() {return id;}
    public String getName() {return name;}
    public int getIdWaterSourceReported() {return idWaterSourceReported;}
    public String getStatus() {return status;}
    public String getTimestamp() {return timestamp;}
    public String getDepartment() {return department;}
    public String getCategory() {return category;}
    public String getNote() {return note;}
    public int getIsVisible() {return isVisible;}

    public void setStatus(String newStatus) {this.status = newStatus;}
}