package com.lostfound.exception;

/**
 * COLLEGE LOST AND FOUND PORTAL
 * Checked exception thrown when a student tries to claim the same item twice.
 */
public class DuplicateClaimException extends Exception {
    public DuplicateClaimException(String message) {
        super(message);
    }
}
