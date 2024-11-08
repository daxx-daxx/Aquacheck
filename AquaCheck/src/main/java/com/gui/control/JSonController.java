package com.gui.control;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;

import java.awt.*;
import java.net.URI;
import java.util.Vector;

import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.Reader;
import java.lang.reflect.Type;

import javax.mail.*;
import javax.mail.internet.*;
import java.util.Properties;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.stage.Stage;
import java.awt.Desktop;
import java.net.URI;
import model.User;

public class JSonController {
    // Función que retorna un vector con el contenido del json
    public static Vector<User> returnVectorFromJsonAArray() {
        Vector<User> usersList = new Vector<User>();

        try (Reader reader = new FileReader("users.json")) {
            Gson gson = new Gson();
            Type tipoListaEmpleados = new TypeToken<Vector<User>>(){}.getType();
            usersList = gson.fromJson(reader, tipoListaEmpleados);
            // Comprueba que el Json no este vacío
            if (usersList == null){usersList = new Vector<User>();}
        } catch (IOException e) {
            e.printStackTrace();
        }
        return usersList;
    }

    // Función que convierte un vector en Json
    public static void vectorToJson(Vector<User> listaEmpleados){
        Gson prettyGson = new GsonBuilder().setPrettyPrinting().create();

        // Escribe el contenido JSON de los usuarios en el archivo users.json
        try(FileWriter writer = new FileWriter("users.json")){
            prettyGson.toJson(listaEmpleados, writer);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    // Método que envía un correo electrónico al String que le pases por parámetro desde la cuenta oficial de AquaCheck
    public static void sendEmail(String to, String subject, String body) {
        // Configuración del servidor SMTP de Gmail
        String host = "smtp.gmail.com";
        String from = "aquacheckenterprise@gmail.com";
        // La contraseña del correo es: iCheckWater4579Times
        // Contraseña de app
        String password = "chta trhq noaw bcay";

        Properties properties = new Properties();
        properties.put("mail.smtp.auth", "true");
        properties.put("mail.smtp.starttls.enable", "true");
        properties.put("mail.smtp.host", host);
        properties.put("mail.smtp.port", "587");

        // Crear sesión de correo
        Session session = Session.getInstance(properties, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(from, password);
            }
        });

        try {
            // Crear el mensaje
            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(from));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(to));
            message.setSubject(subject);
            message.setText(body);

            // Enviar el correo
            Transport.send(message);
            //System.out.println("Correo enviado con éxito");
        } catch (MessagingException e) {
            e.printStackTrace();
        }
    }

    // Método que abre una nueva ventana
    @FXML
    public static void openNewWindow(String title, String route, Button button) {
        try {
            // Cargar el contenido de la nueva ventana desde el archivo FXML
            FXMLLoader loader = new FXMLLoader(JSonController.class.getResource(route));    // getClass()
            Parent root = loader.load();

            // Obtener la ventana actual (Stage)
            Stage stage = (Stage) button.getScene().getWindow();

            // Establecer la nueva escena en el Stage
            stage.setScene(new Scene(root));
            stage.setTitle(title);  // Cambia el título de la ventana
            stage.show();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Método que abre un enlace
    @FXML
    public static void openLink(String link) {
        try {
            Desktop.getDesktop().browse(new URI(link));
        } catch (Exception ex) {
            ex.printStackTrace();
        }
    }
}