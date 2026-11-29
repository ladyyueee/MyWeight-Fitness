package myweigh.service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.time.format.DateTimeParseException;
import java.util.regex.Pattern;

/** Validates text input from forms. Non-numeric values are caught and reported. */
public final class InputValidator {
    private static final Pattern EMAIL = Pattern.compile("^[\\w.+-]+@[\\w-]+(\\.[\\w-]+)+$");

    private InputValidator() {
    }

    public static String requireText(String value, String field) throws InvalidInputException {
        if (value == null || value.trim().isEmpty()) {
            throw new InvalidInputException(field + " is required.");
        }
        return value.trim();
    }

    public static String requireEmail(String value) throws InvalidInputException {
        String email = requireText(value, "Email address");
        if (!EMAIL.matcher(email).matches()) {
            throw new InvalidInputException("Please enter a valid email address.");
        }
        return email.toLowerCase();
    }

    public static void requirePassword(String password, String confirm) throws InvalidInputException {
        if (password == null || password.length() < 6) {
            throw new InvalidInputException("Password must be at least 6 characters.");
        }
        if (!password.equals(confirm)) {
            throw new InvalidInputException("Passwords do not match.");
        }
    }

    public static double parseDouble(String value, String field, double min, double max) throws InvalidInputException {
        String text = requireText(value, field);
        double number;
        try {
            number = Double.parseDouble(text);
        } catch (NumberFormatException e) {
            throw new InvalidInputException(field + " must be a number.");
        }
        if (Double.isNaN(number) || number < min || number > max) {
            throw new InvalidInputException(field + " must be between " + trim(min) + " and " + trim(max) + ".");
        }
        return number;
    }

    public static int parseInt(String value, String field, int min, int max) throws InvalidInputException {
        String text = requireText(value, field);
        int number;
        try {
            number = Integer.parseInt(text);
        } catch (NumberFormatException e) {
            throw new InvalidInputException(field + " must be a whole number.");
        }
        if (number < min || number > max) {
            throw new InvalidInputException(field + " must be between " + min + " and " + max + ".");
        }
        return number;
    }

    public static LocalDate parseDate(String value) throws InvalidInputException {
        try {
            return LocalDate.parse(requireText(value, "Date"));
        } catch (DateTimeParseException e) {
            throw new InvalidInputException("Date must use the format YYYY-MM-DD, for example 2026-11-20.");
        }
    }

    public static LocalTime parseTime(String value) throws InvalidInputException {
        try {
            return LocalTime.parse(requireText(value, "Time"));
        } catch (DateTimeParseException e) {
            throw new InvalidInputException("Time must use the 24-hour format HH:MM, for example 07:30.");
        }
    }

    private static String trim(double v) {
        return v == Math.rint(v) ? String.valueOf((long) v) : String.valueOf(v);
    }
}
