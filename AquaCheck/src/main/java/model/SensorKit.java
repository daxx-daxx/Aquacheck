package model;

import java.util.Vector;

public class SensorKit {
    // Atributos
    private final String id;
    private String name;
    private Vector<SensorsValues> sensorsValues;

    private Vector<String> usersEmailWithVisibleAcces;

    // Métodos
    // Constructor
    public SensorKit(String id, String name) {
        this.id = id;
        this.name = name;
        this.sensorsValues = new Vector<>();
        this.usersEmailWithVisibleAcces = new Vector<>();
    }

    // Getters & Setters
    public String getId(){return id;}
    public String getName() {return name;}
    public Vector<SensorsValues> getSensorsValues(){return sensorsValues;}
    public Vector<String> getUsersEmailWithVisibleAcces(){
        if (usersEmailWithVisibleAcces == null) {return new Vector<>();}
        else {return usersEmailWithVisibleAcces;}
    }
    public void setUsersEmailWithVisibleAcces(Vector<String> newUsersEmailWithVisibleAcces){usersEmailWithVisibleAcces = newUsersEmailWithVisibleAcces;}
}
