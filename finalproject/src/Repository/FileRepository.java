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
import java.util.ArrayList;
import java.util.List;

public class FileRepository<T extends Serializable> {

    private String fileName;

    public FileRepository(String fileName) {
        this.fileName = fileName;
    }

    public void saveAll(List<T> data) {

        try (ObjectOutputStream output =
                new ObjectOutputStream(new FileOutputStream(fileName))) {

            output.writeObject(new ArrayList<>(data));

        } catch (IOException e) {
            System.out.println("Error saving data: " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    public List<T> findAll() {

        File file = new File(fileName);

        if (!file.exists()) {
            return new ArrayList<>();
        }

        try (ObjectInputStream input =
                new ObjectInputStream(new FileInputStream(fileName))) {

            return (List<T>) input.readObject();

        } catch (IOException | ClassNotFoundException e) {
            System.out.println("Error loading data: " + e.getMessage());
            return new ArrayList<>();
        }
    }

    public void add(T object) {

        List<T> data = findAll();

        data.add(object);

        saveAll(data);
    }

    public void delete(T object) {

        List<T> data = findAll();

        data.remove(object);

        saveAll(data);
    }

    public void clear() {
        saveAll(new ArrayList<>());
    }
}