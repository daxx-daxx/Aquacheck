package model;

import java.sql.Timestamp;
import java.util.Date;
import java.util.Vector;

public class User {
    // Atributos
    private final int id;
    private String name;
    private String surname;
    private String role;
    private String email;
    private String password;
    private String phone;
    private Timestamp timestamp;       // Lo maneja la BD
    private int isVisible;
    private Vector<SensorKit> ownedSensorsKits;
    private Vector<SensorKit> visibleSensorsKits;
    private Vector<Invitation> pendingInvitations;
    private Vector<Report> reportList;
    // Métodos
    // Constructor
    public User(int id, String name, String surname, String role, String email, String password, String phone, Timestamp timestamp, int isVisible) {
        this.id = id;
        this.name = name;
        this.surname = surname;
        this.role = role;
        this.email = email;
        this.password = password;
        this.phone = phone;
        this.timestamp = timestamp;
        this.isVisible = isVisible;
        this.ownedSensorsKits = new Vector<>();
        this.visibleSensorsKits = new Vector<>();
        this.pendingInvitations = new Vector<>();
        this.reportList = new Vector<>();
    }

    // Método para el System.out.print
    public String toString() {
        return "User: ("+id+", "+ name +", "+surname+", "+ role +", "+email+", "+phone+", "+timestamp+")";
    }

    // Getters & Setters
    public int getId() {return id;}
    public String getName() {return name;}
    public String getSurname() {return surname;}
    public String getPhone() {return phone;}
    public String getEmail() {return email;}
    public String getPassword() {return password;}
    public Vector<SensorKit> getOwnedSensorsKits() {return ownedSensorsKits;}
    public Vector<SensorKit> getVisibleSensorsKits() {return visibleSensorsKits;}
    public Vector<Invitation> getPendingInvitations() {return pendingInvitations;}
    public Vector<Report> getReportList() {return reportList;}
    public String getRole() {return role;}
    public int getIsVisible() {return isVisible;}

    public void setRole(String newRole) {this.role = newRole;}
    public void setName(String newName) {this.name = newName;}
    public void setSurname(String newSurname) {this.surname = newSurname;}
    public void setEmail(String newEmail) {this.email = newEmail;}
    public void setPhone(String newPhone) {this.phone = newPhone;}
    public void setPassword(String newPassword) {this.password = newPassword;}
    public void setResetPendingInvitations() {pendingInvitations = new Vector<>();}
    public void setResetOwnedWaterSources() {ownedSensorsKits = new Vector<>();}
    public void setResetVisibleWaterSources() {visibleSensorsKits = new Vector<>();}
    public void setResetReportList() {reportList = new Vector<>();}
}