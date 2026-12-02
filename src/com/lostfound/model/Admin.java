package com.lostfound.model;

/**
 * COLLEGE LOST AND FOUND PORTAL
 * Represents the campus administrator who verifies found items and approves claims.
 */
public class Admin extends Person {
    public Admin(String id, String name, String password) {
        super(id, name, password);
    }

    @Override
    public String getRole() {
        return "ADMIN";
    }
}
