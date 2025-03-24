package model;

public class WaterSource {
    // Atributos
    private final int id;

    private String name;

    private double phValue;

    private double turbidityValue;

    private double tdsValue;

    private String timestamp;

    private int isVisible;

    // Métodos
    // Constructor
    public WaterSource(int id, String name, double phValue, double turbidityValue, double tdsValue, String timestamp, int isVisible) {
        this.id = id;
        this.name = name;
        this.phValue = phValue;
        this.turbidityValue = turbidityValue;
        this.tdsValue = tdsValue;
        this.timestamp = timestamp;
        this.isVisible = isVisible;
    }

    // Getters & Setters
    public int getId() {return id;}
    public String getName() {return name;}
    public double getPhValue() {return phValue;}
    public double getTurbidityValue() {return turbidityValue;}
    public double getTdsValue() {return tdsValue;}
    public String getTimestamp() {return timestamp;}
    public int getIsVisible() {return isVisible;}

    public void setName(String name) {this.name = name;}
    public void setPhValue(double phValue) {this.phValue = phValue;}
    public void setTurbidityValue(double turbidityValue) {this.turbidityValue = turbidityValue;}
    public void setTdsValue(double tdsValue) {this.tdsValue = tdsValue;}
    public void setTimestamp(String timestamp) {this.timestamp = timestamp;}
}