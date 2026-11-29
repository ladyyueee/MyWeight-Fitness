package myweigh.service;

import myweigh.model.User;

import java.io.IOException;
import java.io.InputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

/** Saves and loads all user accounts to a local file using Java serialization. */
public class DataStore {
    private final Path file;

    public DataStore(Path file) {
        this.file = file;
    }

    @SuppressWarnings("unchecked")
    public List<User> load() {
        if (!Files.exists(file)) {
            return new ArrayList<>();
        }
        try (InputStream in = Files.newInputStream(file); ObjectInputStream ois = new ObjectInputStream(in)) {
            return (List<User>) ois.readObject();
        } catch (IOException | ClassNotFoundException | ClassCastException e) {
            System.err.println("Could not read saved data (" + e.getMessage() + "). Starting fresh.");
            return new ArrayList<>();
        }
    }

    public void save(List<User> users) {
        try (OutputStream out = Files.newOutputStream(file); ObjectOutputStream oos = new ObjectOutputStream(out)) {
            oos.writeObject(new ArrayList<>(users));
        } catch (IOException e) {
            System.err.println("Could not save data: " + e.getMessage());
        }
    }
}