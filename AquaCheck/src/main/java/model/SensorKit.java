package model;

import java.util.Vector;

public class SensorKit {
    // Atributos
    private final String id;
    private String name;
    private Vector<SensorsValues> sensorsValues;

    private Vector<User> usersWithAcces;

    // Métodos
    // Constructor
    public SensorKit(String id, String name) {
        this.id = id;
        this.name = name;
        this.sensorsValues = new Vector<>();
        this.usersWithAcces = new Vector<>();
    }

    // Getters & Setters
    public String getId(){return id;}
    public String getName() {return name;}
    public Vector<SensorsValues> getSensorsValues(){return sensorsValues;}
    public Vector<User> getUsersWithAcces(){return usersWithAcces;}
}
