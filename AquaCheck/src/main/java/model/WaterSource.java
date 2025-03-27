package model;

import java.sql.Timestamp;
import java.util.Vector;

public class WaterSource {
    // Atributos
    private final int id;

    private String name;

    private Timestamp timestamp;

    private int isVisible;

    private Vector<SensorsValues> sensorsValues;

    private Vector<String> usersEmailWithVisibleAcces;

    // Métodos
    // Constructor
    public WaterSource(int id, String name, Timestamp timestamp, int isVisible) {
        this.id = id;
        this.name = name;
        this.timestamp = timestamp;
        this.isVisible = isVisible;
        this.sensorsValues = new Vector<>();
        this.usersEmailWithVisibleAcces = new Vector<>();
    }

    // Getters & Setters
    public int getId() {return id;}
    public String getName() {return name;}
    public Timestamp getTimestamp() {return timestamp;}
    public int getIsVisible() {return isVisible;}
    public Vector<SensorsValues> getSensorsValues(){return sensorsValues;}
    public Vector<String> getUsersEmailWithVisibleAcces(){
        if (usersEmailWithVisibleAcces == null) {return new Vector<>();}
        else {return usersEmailWithVisibleAcces;}
    }

    public void setName(String name) {this.name = name;}
}