package com.lostfound.model;

/**
 * COLLEGE LOST AND FOUND PORTAL
 * Represents a college student who can report and claim items.
 */
public class Student extends Person {
    private final String department;

    public Student(String rollNumber, String name, String department, String password) {
        super(rollNumber, name, password);
        this.department = department;
    }

    public String getRollNumber() {
        return getId();
    }

    public String getDepartment() {
        return department;
    }

    @Override
    public String getRole() {
        return "STUDENT";
    }
}
