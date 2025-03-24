package model;

public class View {
    // Atributos
    private final int idUser;

    private final int idWaterSource;

    private int relationWithWaterSource;

    private String timestamp;

    // Métodos
    // Constructor
    public View(int idUser, int idWaterSource, int relationWithWaterSource, String timestamp) {
        this.idUser = idUser;
        this.idWaterSource = idWaterSource;
        this.relationWithWaterSource = relationWithWaterSource;
        this.timestamp = timestamp;
    }

    // Getters & Setters
    public int getIdUser() {return idUser;}
    public int getIdWaterSource() {return idWaterSource;}
    public int getRelationWithWaterSource() {return relationWithWaterSource;}
    public String getTimestamp() {return timestamp;}
}