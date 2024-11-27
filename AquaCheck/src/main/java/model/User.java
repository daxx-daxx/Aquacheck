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
    private Timestamp timestamp;
    private Vector<SensorKit> ownedSensorsKits;
    private Vector<SensorKit> visibleSensorsKits;
    private Vector<Invitation> pendingInvitations;
    // Métodos
    // Constructor
    public User(int id, String name, String surname, String role, String email, String password, String phone) {
        this.id = id;
        this.name = name;
        this.surname = surname;
        this.role = role;
        this.email = email;
        this.password = password;
        this.phone = phone;
        this.timestamp = new Timestamp(new Date().getTime());
        this.ownedSensorsKits = new Vector<>();
        this.visibleSensorsKits = new Vector<>();
        this.pendingInvitations = new Vector<>();
    }

    // Método para el System.out.print
    public String toString() {
        return "User: ("+id+", "+ name +", "+surname+", "+ role +", "+email+", "+phone+", "+timestamp+")";
    }

    // Getters & Setters
    public int getId(){return id;}
    public String getName(){return name;}
    public String getSurname(){return surname;}
    public String getEmail(){return email;}
    public String getPassword(){return password;}
    public Vector<SensorKit> getOwnedSensorsKits(){return ownedSensorsKits;}
    public Vector<SensorKit> getVisibleSensorsKits(){return visibleSensorsKits;}
    public Vector<Invitation> getPendingInvitations(){return pendingInvitations;}
    public String getRole(){return role;}
    public void setRole(String newRole){role = newRole;}
}