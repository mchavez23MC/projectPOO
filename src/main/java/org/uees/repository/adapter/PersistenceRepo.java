package org.uees.repository.adapter;

import org.uees.model.Granja;

import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public class PersistenceRepo {
    private final Path path;

    public PersistenceRepo(String path) {
        this.path = Paths.get(path);
    }

    public Granja load() throws IOException, ClassNotFoundException {
        if (Files.notExists(path)) {
            return null;
        }
        try (ObjectInputStream in = new ObjectInputStream(new FileInputStream(path.toFile()))) {
            return (Granja) in.readObject();
        }
    }

    public void save(Granja entity) throws IOException {
        if (path.getParent() != null && Files.notExists(path.getParent())) {
            Files.createDirectories(path.getParent());
        }
        try (ObjectOutputStream out = new ObjectOutputStream(new FileOutputStream(path.toFile()))) {
            out.writeObject(entity);
        }
    }

    public void borrarPartida() throws IOException {
        Files.deleteIfExists(path);
    }

}
