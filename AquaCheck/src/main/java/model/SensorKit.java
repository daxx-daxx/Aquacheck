package model;

import java.util.Vector;

public class SensorKit {
    // Atributos
    private final String id;
    private String name;
    private boolean isOwnedByUser;
    private Vector<SensorsValues> sensorsValues;

    // Métodos
    // Constructor
    public SensorKit(String id, String name, boolean isOwnedByUser) {
        this.id = id;
        this.name = name;
        this.isOwnedByUser = isOwnedByUser;
        this.sensorsValues = new Vector<>();
    }

    // Getters & Setters
    public String getId(){return id;}
    public String getName() {return name;}
    public Vector<SensorsValues> getSensorsValues(){return sensorsValues;}
    public boolean getIsOwnedByUser() {return isOwnedByUser;}
    public void setIsOwnedByUSer(boolean newValue){isOwnedByUser = newValue;}
    public void setSensorsValues(Vector<SensorsValues> newSensorValues){sensorsValues = newSensorValues;}
}
