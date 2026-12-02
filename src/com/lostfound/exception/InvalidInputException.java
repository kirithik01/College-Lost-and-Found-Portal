package com.lostfound.exception;

/**
 * COLLEGE LOST AND FOUND PORTAL
 * Checked exception thrown when user input fails validation rules.
 */
public class InvalidInputException extends Exception {
    public InvalidInputException(String message) {
        super(message);
    }
}
