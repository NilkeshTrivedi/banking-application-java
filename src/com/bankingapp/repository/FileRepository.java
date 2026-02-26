package com.bankingapp.repository;

import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class FileRepository<T> {

    private final String filePath;

    public FileRepository(String filePath) {
        this.filePath = filePath;
        // Ensure parent directories exist
        File file = new File(filePath);
        if (file.getParentFile() != null) {
            file.getParentFile().mkdirs();
        }
    }

    public void saveAll(List<T> dataList) {
        try (ObjectOutputStream oos = new ObjectOutputStream(new FileOutputStream(filePath))) {
            oos.writeObject(dataList);
        } catch (IOException e) {
            throw new RuntimeException("Error saving data to file: " + filePath, e);
        }
    }

    @SuppressWarnings("unchecked")
    public List<T> findAll() {
        File file = new File(filePath);
        if (!file.exists()) return new ArrayList<>();
        try (ObjectInputStream ois = new ObjectInputStream(new FileInputStream(filePath))) {
            return (List<T>) ois.readObject();
        } catch (IOException | ClassNotFoundException e) {
            throw new RuntimeException("Error reading data from file: " + filePath, e);
        }
    }

    public String getFilePath() {
        return filePath;
    }
}