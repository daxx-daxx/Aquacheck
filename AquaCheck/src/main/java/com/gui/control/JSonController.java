package com.gui.control;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;

import java.net.URI;
import java.util.*;

import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.Reader;
import java.lang.reflect.Type;

import javax.mail.*;
import javax.mail.internet.*;

import javafx.animation.FadeTransition;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.stage.Stage;
import java.awt.Desktop;

import model.Report;
import model.SensorKit;
import org.mindrot.jbcrypt.BCrypt;

import javafx.util.Duration;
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
        Thread emailThread = new Thread(() -> {
            try {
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
                //e.printStackTrace();
            }
        });
        // Marcar el hilo como demonio para que no bloquee al cerrar la aplicación
        emailThread.setDaemon(true);

        // Iniciar el hilo
        emailThread.start();
    }

    // Método que abre una nueva ventana
    @FXML
    public static void openNewWindow(String title, String route, Button button) {
        try {
            // Load the new scene content from FXML
            FXMLLoader loader = new FXMLLoader(JSonController.class.getResource(route));
            Parent root = loader.load();

            // Get the current stage
            Stage stage = (Stage) button.getScene().getWindow();

            // Start fade-out transition
            createTransition(stage, title, root).play();

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    // Método que comprueba que un String no tiene números
    public static boolean noNumbers(String texto) {
        for (int i = 0; i < texto.length(); i++) {
            if (Character.isDigit(texto.charAt(i))) {
                return false;       // Si encuentra un número, retorna false
            }
        }
        return true;                // Retorna true si no hay números
    }

    // Método que comprueba que el String son solo números o el caracter '+'
    public static boolean onlyNumbers(String texto) {
        for (int i = 0; i < texto.length(); i++) {
            char c = texto.charAt(i);
            if (!Character.isDigit(c) && c != '+') {
                return false;       // Retorna false si encuentra un carácter distinto de dígito o '+'
            }
        }
        return true;                // Retorna true si solo hay números o '+'
    }

    public static FadeTransition createTransition(Stage stage, String title, Parent root){
        // Apply a fade-out transition to the current scene root
        FadeTransition fadeOut = new FadeTransition(Duration.millis(200), stage.getScene().getRoot());
        fadeOut.setFromValue(1.0);
        fadeOut.setToValue(0.0);

        fadeOut.setOnFinished(event -> {
            // Set the new scene content without creating a new window
            stage.getScene().setRoot(root);  // Replace only the root element
            stage.setTitle(title);  // Update the title

            // Apply a fade-in transition to the new root
            FadeTransition fadeIn = new FadeTransition(Duration.millis(200), root);
            fadeIn.setFromValue(0.0);
            fadeIn.setToValue(1.0);
            fadeIn.play();
        });
        return fadeOut;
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

    // Método que comprueba que un email no tenga caracteres inválidos
    public static boolean hasInvalidCharacters(String email) {
        String invalidChars = " ,:;<>[]{}()\\";
        for (char c : email.toCharArray()) {
            if (invalidChars.indexOf(c) != -1) {
                return true;
            }
        }
        return false;
    }

    // Método que encripta la contraseña
    public static String hashPassword(String plainPassword) {
        return BCrypt.hashpw(plainPassword, BCrypt.gensalt());
    }

    // Método que nos dice si la contraseña que pasamos es la misma que la guardada encritada
    public static boolean verifyPassword(String plainPassword, String hashedPassword) {
        return BCrypt.checkpw(plainPassword, hashedPassword);
    }

    // Método que te devuelve un String (password) con X caracteres aleatorios
    public static String generateRandomString(int nCharacters) {
        String characters = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789";
        StringBuilder result = new StringBuilder();
        Random random = new Random();

        for (int i = 0; i < nCharacters; i++) {
            int index = random.nextInt(characters.length());
            result.append(characters.charAt(index));
        }

        return result.toString();
    }

    // Método que te devuelve un id utilizable para User
    public static int generateUniqueIdUsers(Vector<User> usersList) {
        Set<Integer> existingIds = new HashSet<>();

        // Recorre todos los usuarios y sus Sensor Kits para recopilar los IDs existentes
        for (User user : usersList) {
            existingIds.add(user.getId());
        }

        // Genera un nuevo ID único
        int id = 1; // Valor mínimo
        while (existingIds.contains(id)) {
            id++;
        }

        return id;
    }

    // Método que te devuelve un id utilizable para Report
    public static int generateUniqueIdReports(Vector<User> usersList) {
        Set<Integer> existingIds = new HashSet<>();

        // Recorre todos los usuarios y sus Sensor Kits para recopilar los IDs existentes
        for (User user : usersList) {
            for (Report report : user.getReportList()) {
                existingIds.add(report.getId());
            }
        }

        // Genera un nuevo ID único
        int id = 1; // Valor mínimo
        while (existingIds.contains(id)) {
            id++;
        }

        return id;
    }
}