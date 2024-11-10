package model;

import java.sql.Timestamp;
import java.util.Date;

public class User {
    // Atributos
    private final int id;
    private String name;
    private String surname;
    private String role;
    private String email;
    private String password;
    private String phone;
    private Timestamp timestamp;
    // Métodos
    // Constructor
    public User(int id, String name, String surname, String role, String email, String password, String phone) {
        this.id = id;
        this.name = name;
        this.surname = surname;
        this.role = role;
        this.email = email;
        this.password = password;
        this.phone = phone;
        this.timestamp = new Timestamp(new Date().getTime());
    }
    // Método para el System.out.print
    public String toString() {
        return "User: ("+id+", "+ name +", "+surname+", "+ role +", "+email+", "+phone+", "+timestamp+")";
    }
    // Getters & Setters
    public String getName(){
        return name;
    }
    public String getEmail(){return email;}
    public String getPassword(){return password;}
    public void setRole(String newRole){role = newRole;}
}