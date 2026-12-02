package com.lostfound.exception;

/**
 * COLLEGE LOST AND FOUND PORTAL
 * Checked exception thrown when a requested item or claim cannot be found.
 */
public class ItemNotFoundException extends Exception {
    public ItemNotFoundException(String message) {
        super(message);
    }
}
