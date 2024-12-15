package model;

import java.sql.Timestamp;
import java.util.Date;

public class SensorsValues {
    // Atributos
    private double phValue;
    private double turbidityValue;
    private double tdlValue;
    private Timestamp timestamp;

    // Métodos
    // Constructor
    public SensorsValues(double phValue, double turbidityValue, double tdlValue) {
        this.phValue = phValue;
        this.turbidityValue = turbidityValue;
        this.tdlValue = tdlValue;
        this.timestamp = new Timestamp(new Date().getTime());
    }

    // Getters & Setters
    public double getPhValue() {return phValue;}
    public double getTurbidityValue() {return turbidityValue;}
    public double getTDLValue() {return tdlValue;}
    public Timestamp getTimestamp() {return timestamp;}
}