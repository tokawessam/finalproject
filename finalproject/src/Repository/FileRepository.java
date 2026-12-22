/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Class.java to edit this template
 */
package Repository;

/**
 *
 * @author lenovo
 */
import java.io.*;
import java.nio.file.*;
import java.util.ArrayList;
import java.util.List;

public class FileRepository<T extends Serializable>
        implements Repository<T> {

    private final String fileName;

    public FileRepository(String fileName) {
        this.fileName = fileName;
    }

    public synchronized void saveAll(List<T> data) {

        Path target = Paths.get(fileName);
        Path temporary = Paths.get(fileName + ".tmp");

        try {

            Path parent = target.toAbsolutePath().getParent();

            if (parent != null) {
                Files.createDirectories(parent);
            }

            try (ObjectOutputStream output
                    = new ObjectOutputStream(
                            new FileOutputStream(temporary.toFile()))) {

                output.writeObject(new ArrayList<>(data));
                output.flush();
            }

            try {
                Files.move(
                        temporary,
                        target,
                        StandardCopyOption.REPLACE_EXISTING,
                        StandardCopyOption.ATOMIC_MOVE
                );

            } catch (AtomicMoveNotSupportedException e) {

                Files.move(
                        temporary,
                        target,
                        StandardCopyOption.REPLACE_EXISTING
                );
            }

        } catch (IOException e) {

            throw new IllegalStateException(
                    "Error saving file: " + fileName, e
            );
        }
    }

    @SuppressWarnings("unchecked")
    public synchronized List<T> findAll() {

        File file = new File(fileName);

        if (!file.exists()) {
            return new ArrayList<>();
        }

        try (ObjectInputStream input
                = new ObjectInputStream(
                        new FileInputStream(file))) {

            Object data = input.readObject();

            if (!(data instanceof List<?>)) {
                throw new IllegalStateException(
                        "Invalid data format in file: " + fileName
                );
            }

            return (List<T>) data;

        } catch (IOException | ClassNotFoundException
                | ClassCastException e) {

            throw new IllegalStateException(
                    "Error loading file: " + fileName, e
            );
        }
    }

    public synchronized void add(T object) {

        if (object == null) {
            throw new IllegalArgumentException(
                    "Cannot add a null object."
            );
        }

        List<T> data = findAll();

        data.add(object);

        saveAll(data);
    }

    public synchronized void delete(T object) {

        if (object == null) {
            throw new IllegalArgumentException(
                    "Cannot delete a null object."
            );
        }

        List<T> data = findAll();

        if (data.remove(object)) {
            saveAll(data);
        }
    }

    public synchronized void clear() {

        saveAll(new ArrayList<>());
    }
}
