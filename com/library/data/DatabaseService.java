package com.library.data;

import com.library.model.Student;
import com.library.model.Book;

import java.io.BufferedReader;
import java.io.FileNotFoundException;
import java.io.FileReader;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;

//read from txt
public class DatabaseService {

    private static final String STUDENT_FILE = "students.txt";
    private static final String BOOK_FILE = "books.txt";

    // 
    public Student findStudentById(String id) {
        try (BufferedReader reader = new BufferedReader(new FileReader(STUDENT_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length == 2 && parts[0].trim().equalsIgnoreCase(id)) {
                    return new Student(parts[0].trim(), parts[1].trim());
                }
            }
        } catch (FileNotFoundException e) {
            System.err.println("Error: Student file not found: " + STUDENT_FILE);
        } catch (IOException e) {
            System.err.println("Error reading student file: " + e.getMessage());
        }
        return null; // Not found or error
    }

    // Finnind work
    public Book findBookById(String id) {
        try (BufferedReader reader = new BufferedReader(new FileReader(BOOK_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length == 3 && parts[0].trim().equalsIgnoreCase(id)) {
                    try {
                        String bookId = parts[0].trim();
                        String bookName = parts[1].trim();
                        double bookPrice = Double.parseDouble(parts[2].trim()); 
                        return new Book(bookId, bookName, bookPrice);
                    } catch (NumberFormatException e) {
                        System.err.println("Error: Bad price format for book ID " + id + ": " + e.getMessage());
                        return null; 
                    }
                }
            }
        } catch (FileNotFoundException e) {
            System.err.println("Error: Book file not found: " + BOOK_FILE);
        } catch (IOException e) {
            System.err.println("Error reading book file: " + e.getMessage());
        }
        return null; //showage of error
    }


    // 
    public Map<String, Student> getAllStudents() throws IOException {
        Map<String, Student> students = new HashMap<>();
        try (BufferedReader reader = new BufferedReader(new FileReader(STUDENT_FILE))) {
            String line;
            while ((line = reader.readLine()) != null) {
                String[] parts = line.split(",");
                if (parts.length == 2) {
                    String id = parts[0].trim();
                    String name = parts[1].trim();
                    students.put(id, new Student(id, name));
                }
            }
        } catch (FileNotFoundException e) {
            // 
            throw new IOException("Student file not found: " + STUDENT_FILE, e);
        }
        return students;
    }
}
