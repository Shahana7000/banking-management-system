package com.shahana.banking.Util;

import java.util.regex.Pattern;

public final class ValidationUtil {
    private static final Pattern NAME_PATTERN = Pattern.compile("^[A-Za-z][A-Za-z .'-]{1,99}$");
    private static final Pattern PHONE_PATTERN = Pattern.compile("^\\d{10}$");
    private static final Pattern EMAIL_PATTERN = Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");
    private static final Pattern PAN_PATTERN = Pattern.compile("^[A-Z]{5}[0-9]{4}[A-Z]$");

    // Private constructor prevents creating objects of a static utility class.
    private ValidationUtil() {
    }

    public static boolean isNotBlank(String value) {
        return value != null && !value.trim().isEmpty();
    }

    public static boolean isValidName(String name) {
        return isNotBlank(name) && NAME_PATTERN.matcher(name.trim()).matches();
    }

    public static boolean isValidPhone(String phone) {
        return isNotBlank(phone) && PHONE_PATTERN.matcher(phone.trim()).matches();
    }

    public static boolean isValidEmail(String email) {
        return isNotBlank(email) && EMAIL_PATTERN.matcher(email.trim()).matches();
    }

    public static boolean isValidPan(String pan) {
        return isNotBlank(pan) && PAN_PATTERN.matcher(pan.trim().toUpperCase()).matches();
    }

    public static boolean isPositiveAmount(double amount) {
        return amount > 0;
    }

    public static boolean isPositiveId(int id) {
        return id > 0;
    }

    public static String requireNotBlank(String value, String fieldName) {
        if (!isNotBlank(value)) {
            throw new IllegalArgumentException(fieldName + " cannot be empty.");
        }
        return value.trim();
    }

    public static String requireValidName(String name) {
        if (!isValidName(name)) {
            throw new IllegalArgumentException("Invalid customer name. Use 2-100 letters.");
        }
        return name.trim();
    }

    public static String requireValidPhone(String phone) {
        if (!isValidPhone(phone)) {
            throw new IllegalArgumentException("Invalid phone number. Expected 10 digits.");
        }
        return phone.trim();
    }

    public static String requireValidEmail(String email) {
        if (!isValidEmail(email)) {
            throw new IllegalArgumentException("Invalid email format.");
        }
        return email.trim();
    }

    public static String requireValidPan(String pan) {
        if (!isValidPan(pan)) {
            throw new IllegalArgumentException("Invalid PAN format. Expected format like ABCDE1234F.");
        }
        return pan.trim().toUpperCase();
    }
}