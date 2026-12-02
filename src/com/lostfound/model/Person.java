package com.lostfound.model;

/**
 * COLLEGE LOST AND FOUND PORTAL
 * Abstract base class representing a user of the portal (Student or Admin).
 */
public abstract class Person {
    private final String id;
    private final String name;
    private final String password;

    public Person(String id, String name, String password) {
        this.id = id;
        this.name = name;
        this.password = password;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getPassword() {
        return password;
    }

    public abstract String getRole();
}
