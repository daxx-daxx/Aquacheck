package model;

import java.sql.Timestamp;
import java.util.Date;

public class SensorsValues {
    // Atributos
    private final int id;

    private final int idWaterSource;

    private double phValue;

    private double turbidityValue;

    private double tdsValue;

    private Timestamp timestamp;

    // Métodos
    // Constructor
    public SensorsValues(int id, int idWaterSource, double phValue, double turbidityValue, double tdsValue, Timestamp timestamp) {
        this.id = id;
        this.idWaterSource = idWaterSource;
        this.phValue = phValue;
        this.turbidityValue = turbidityValue;
        this.tdsValue = tdsValue;
        this.timestamp = timestamp;
    }
    // Constructor02 que recibe un objeto SensorsValues
    public SensorsValues(SensorsValues sensorsValues) {
        this.id = sensorsValues.getId();
        this.idWaterSource = sensorsValues.getIdWaterSource();
        this.phValue = sensorsValues.getPhValue();
        this.turbidityValue = sensorsValues.getTurbidityValue();
        this.tdsValue = sensorsValues.getTDSValue();
        this.timestamp = sensorsValues.getTimestamp();
    }

    // Getters & Setters
    public int getId() {return id;}
    public int getIdWaterSource() {return idWaterSource;}
    public double getPhValue() {return phValue;}
    public double getTurbidityValue() {return turbidityValue;}
    public double getTDSValue() {return tdsValue;}
    public Timestamp getTimestamp() {return timestamp;}
}