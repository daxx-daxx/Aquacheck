package org.example.aquacheck_clean.control;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.reflect.TypeToken;
import java.util.Vector;

import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.io.Reader;
import java.lang.reflect.Type;

import com.gui.aquacheck.model.User;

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
}