package org.uees.repository.config;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import org.uees.model.Granja;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class JsonConfig{
    private final Gson gson;
    private final Path path;

    public JsonConfig(String path) {
        this.gson = new GsonBuilder()
                .setPrettyPrinting()
                .create();
        this.path = Paths.get(path);
    }

    public Granja load() throws IOException {
        if(Files.notExists(path)){
            return null;
        }
        String jsonString = Files.readString(path);
        return gson.fromJson(jsonString, Granja.class);
    }

    public void save(Granja entity) throws IOException {
        if(path.getParent() != null && Files.notExists(path.getParent())) {
            Files.createDirectories(path.getParent());
        }
        String jsonString = gson.toJson(entity);
        Files.writeString(path, jsonString);
    }

}
