package Data;

import Models.AppointmentSystem;

import java.io.IOException;
import java.io.InputStream;
import java.io.ObjectInputStream;
import java.io.ObjectOutputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.nio.file.StandardCopyOption;

// Saves and loads the whole AppointmentSystem (doctors, patients, appointments,
// ratings and medical records) to a file so data survives between sessions.
public class DataStore {
    private static final Path DATA_FILE = Paths.get("docqueue.dat");
    private static final Path TEMP_FILE = Paths.get("docqueue.dat.tmp");

    private DataStore() {
    }

    // Returns the saved system, or a new empty one if there is no (readable) save file.
    public static AppointmentSystem load() {
        if (!Files.exists(DATA_FILE)) {
            return new AppointmentSystem();
        }
        try (InputStream file = Files.newInputStream(DATA_FILE);
             ObjectInputStream in = new ObjectInputStream(file)) {
            return (AppointmentSystem) in.readObject();
        } catch (IOException | ClassNotFoundException | ClassCastException e) {
            System.err.println("Could not load saved data from " + DATA_FILE + ": " + e);
            return new AppointmentSystem();
        }
    }

    // Writes to a temporary file first, then replaces the real file,
    // so a crash in the middle of saving can't corrupt existing data.
    public static void save(AppointmentSystem system) {
        try {
            try (OutputStream file = Files.newOutputStream(TEMP_FILE);
                 ObjectOutputStream out = new ObjectOutputStream(file)) {
                out.writeObject(system);
            }
            try {
                Files.move(TEMP_FILE, DATA_FILE,
                        StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            } catch (IOException atomicNotSupported) {
                Files.move(TEMP_FILE, DATA_FILE, StandardCopyOption.REPLACE_EXISTING);
            }
        } catch (IOException e) {
            System.err.println("Could not save data to " + DATA_FILE + ": " + e);
        }
    }
}
