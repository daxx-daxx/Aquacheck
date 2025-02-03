package model;

import java.sql.Timestamp;
import java.util.Date;

public class SensorsValues {
    // Atributos
    private double phValue;
    private double turbidityValue;
    private double tdsValue;
    private Timestamp timestamp;

    // Métodos
    // Constructor
    public SensorsValues(double phValue, double turbidityValue, double tdsValue) {
        this.phValue = phValue;
        this.turbidityValue = turbidityValue;
        this.tdsValue = tdsValue;
        this.timestamp = new Timestamp(new Date().getTime());
    }

    // Getters & Setters
    public double getPhValue() {return phValue;}
    public double getTurbidityValue() {return turbidityValue;}
    public double getTDSValue() {return tdsValue;}
    public Timestamp getTimestamp() {return timestamp;}
}