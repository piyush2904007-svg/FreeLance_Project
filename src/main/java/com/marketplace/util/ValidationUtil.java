package com.marketplace.util;

import com.marketplace.exception.ValidationException;
import java.time.LocalDate;
import java.util.regex.Pattern;

/**
 * Utility class providing static input validation methods.
 */
public final class ValidationUtil {

    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    private ValidationUtil() {}

    public static void requireNonBlank(String value, String fieldName) {
        if (value == null || value.trim().isEmpty()) {
            throw new ValidationException(fieldName + " cannot be blank.");
        }
    }

    public static void validateUsername(String username) {
        requireNonBlank(username, "Username");
        if (username.trim().length() < 3 || username.trim().length() > 30) {
            throw new ValidationException("Username must be between 3 and 30 characters.");
        }
    }

    public static void validatePassword(String password) {
        requireNonBlank(password, "Password");
        if (password.length() < 6) {
            throw new ValidationException("Password must be at least 6 characters long.");
        }
    }

    public static void validateEmail(String email) {
        requireNonBlank(email, "Email");
        if (!EMAIL_PATTERN.matcher(email.trim()).matches()) {
            throw new ValidationException("Invalid email format: " + email);
        }
    }

    public static void validatePositive(double amount, String fieldName) {
        if (amount <= 0) {
            throw new ValidationException(fieldName + " must be greater than zero.");
        }
    }

    public static void validatePositive(int count, String fieldName) {
        if (count <= 0) {
            throw new ValidationException(fieldName + " must be greater than zero.");
        }
    }

    public static void validateRating(int rating) {
        if (rating < 1 || rating > 5) {
            throw new ValidationException("Rating must be an integer between 1 and 5.");
        }
    }

    public static void validateDeadline(LocalDate deadline) {
        if (deadline == null) {
            throw new ValidationException("Project deadline is required.");
        }
        if (deadline.isBefore(LocalDate.now())) {
            throw new ValidationException("Project deadline cannot be in the past.");
        }
    }
}
