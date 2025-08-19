package store;

import model.*;
import com.google.gson.Gson;
import com.google.gson.reflect.TypeToken;
import java.io.*;
import java.util.ArrayList;
import java.util.List;

public class DataStore {
    private static final String BOOKS_FILE = "books.json";
    private static final String USERS_FILE = "users.json";
    private static final Gson gson = new Gson();

    // Save list to JSON file
    private static <T> void saveToJson(String fileName, List<T> list) {
        try (Writer writer = new FileWriter(fileName)) {
            gson.toJson(list, writer);
        } catch (IOException e) {
            System.err.println("Error saving " + fileName + ": " + e.getMessage());
        }
    }

    // Load list from JSON file
    private static <T> List<T> loadFromJson(String fileName, java.lang.reflect.Type type) {
        File file = new File(fileName);
        if (!file.exists())
            return new ArrayList<>();
        try (Reader reader = new FileReader(file)) {
            List<T> list = gson.fromJson(reader, type);
            return list != null ? list : new ArrayList<>();
        } catch (IOException e) {
            System.err.println("Error loading " + fileName + ": " + e.getMessage());
            return new ArrayList<>();
        }
    }

    // Books
    public List<Book> readBooks() {
        return loadFromJson(BOOKS_FILE, new TypeToken<List<Book>>() {
        }.getType());
    }

    public void writeBooks(List<Book> books) {
        saveToJson(BOOKS_FILE, books);
    }

    // Users (DTO)
    public List<UserDTO> readUsersRaw() {
        return loadFromJson(USERS_FILE, new TypeToken<List<UserDTO>>() {
        }.getType());
    }

    public void writeUsersRaw(List<UserDTO> users) {
        saveToJson(USERS_FILE, users);
    }

}
