package com.lostfound.util;

import com.lostfound.exception.InvalidInputException;

import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/**
 * COLLEGE LOST AND FOUND PORTAL
 * Server-side validation helpers for forms and API requests.
 */
public final class Validator {
    private Validator() {
    }

    public static String requireNonEmpty(String value, String fieldName) throws InvalidInputException {
        if (value == null || value.trim().isEmpty()) {
            throw new InvalidInputException(fieldName + " is required and cannot be empty.");
        }
        return value.trim();
    }

    public static String validateRollNumber(String rollNumber) throws InvalidInputException {
        String cleaned = requireNonEmpty(rollNumber, "Roll number").toUpperCase();
        if (!cleaned.matches("^[A-Z0-9]{4,15}$")) {
            throw new InvalidInputException("Roll number must be 4 to 15 letters/digits (for example, 22IT101).");
        }
        return cleaned;
    }

    public static String validatePassword(String password) throws InvalidInputException {
        String cleaned = requireNonEmpty(password, "Password");
        if (cleaned.length() < 4) {
            throw new InvalidInputException("Password must be at least 4 characters long.");
        }
        return cleaned;
    }

    public static String validatePhone(String phone) throws InvalidInputException {
        String cleaned = requireNonEmpty(phone, "Contact number");
        if (!cleaned.matches("^\\d{10}$")) {
            throw new InvalidInputException("Contact number must be exactly 10 digits.");
        }
        return cleaned;
    }

    public static String validateDate(String dateStr) throws InvalidInputException {
        String cleaned = requireNonEmpty(dateStr, "Date");
        LocalDate parsed;
        try {
            parsed = LocalDate.parse(cleaned);
        } catch (DateTimeParseException e) {
            throw new InvalidInputException("Date must be a valid calendar date in YYYY-MM-DD format.");
        }
        if (parsed.isAfter(LocalDate.now())) {
            throw new InvalidInputException("Date cannot be in the future.");
        }
        return parsed.toString();
    }

    public static String validateProof(String proof) throws InvalidInputException {
        String cleaned = requireNonEmpty(proof, "Proof of ownership");
        if (cleaned.length() < 10) {
            throw new InvalidInputException("Proof of ownership must be at least 10 characters long.");
        }
        return cleaned;
    }
}
