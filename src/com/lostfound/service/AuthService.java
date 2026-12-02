package com.lostfound.service;

import com.lostfound.exception.InvalidInputException;
import com.lostfound.model.Admin;
import com.lostfound.model.Person;
import com.lostfound.model.Student;
import com.lostfound.util.FileManager;
import com.lostfound.util.Validator;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.UUID;

/**
 * COLLEGE LOST AND FOUND PORTAL
 * Manages student registration, login, admin login, and session tokens.
 */
public class AuthService {
    private static final String ADMIN_PASSWORD = "admin123";

    private final FileManager fileManager;
    private final HashMap<String, Student> students = new HashMap<>();
    private final HashMap<String, Person> sessions = new HashMap<>();
    private final Admin admin = new Admin("ADMIN", "Campus Administrator", ADMIN_PASSWORD);

    public AuthService(FileManager fileManager) {
        this.fileManager = fileManager;
        List<Student> loaded = fileManager.loadUsers();
        for (Student student : loaded) {
            students.put(student.getRollNumber().toUpperCase(), student);
        }
    }

    public synchronized Student registerStudent(String rollNumber, String name,
                                            String department, String password) throws InvalidInputException {
        String validRoll = Validator.validateRollNumber(rollNumber);
        String validName = Validator.requireNonEmpty(name, "Full name");
        String validDept = Validator.requireNonEmpty(department, "Department");
        String validPass = Validator.validatePassword(password);

        if (students.containsKey(validRoll)) {
            throw new InvalidInputException("Roll number " + validRoll + " is already registered.");
        }

        Student student = new Student(validRoll, validName, validDept, validPass);
        students.put(validRoll, student);
        fileManager.saveUsersAsync(new ArrayList<>(students.values()));
        return student;
    }

    public synchronized String loginStudent(String rollNumber, String password) throws InvalidInputException {
        String validRoll = Validator.validateRollNumber(rollNumber);
        String validPass = Validator.requireNonEmpty(password, "Password");

        Student student = students.get(validRoll);
        if (student == null || !student.getPassword().equals(validPass)) {
            throw new InvalidInputException("Invalid roll number or password.");
        }

        String token = UUID.randomUUID().toString();
        sessions.put(token, student);
        return token;
    }

    public synchronized String loginAdmin(String password) throws InvalidInputException {
        String validPass = Validator.requireNonEmpty(password, "Admin password");
        if (!admin.getPassword().equals(validPass)) {
            throw new InvalidInputException("Incorrect administrator password.");
        }

        String token = UUID.randomUUID().toString();
        sessions.put(token, admin);
        return token;
    }

    public synchronized Person getPersonByToken(String token) {
        if (token == null || token.trim().isEmpty()) {
            return null;
        }
        return sessions.get(token.trim());
    }

    public synchronized Student getStudentByRoll(String rollNumber) {
        if (rollNumber == null) {
            return null;
        }
        return students.get(rollNumber.toUpperCase());
    }

    public synchronized void logout(String token) {
        if (token != null) {
            sessions.remove(token.trim());
        }
    }
}
