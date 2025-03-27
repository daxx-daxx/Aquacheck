package model;

import java.sql.Timestamp;

public class Chat {
    // Atributos
    private final int idSender;

    private final int idReceiver;

    private String msg;

    private Timestamp timestamp;

    // Métodos
    // Constructor
    public Chat(int idSender, int idReceiver, String msg, Timestamp timestamp) {
        this.idSender = idSender;
        this.idReceiver = idReceiver;
        this.msg = msg;
        this.timestamp = timestamp;
    }

    // Getters & Setters
    public int getIdSender() {return idSender;}
    public int getIdReceiver() {return idReceiver;}
    public String getMsg() {return msg;}
    public Timestamp getTimestamp() {return timestamp;}
}