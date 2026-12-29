package com.shahana.banking.Util;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;

/**
 * Utility class for formatting and parsing dates and timestamps.
 */
public final class DateUtil {
    private static final DateTimeFormatter DATE_TIME_FORMATTER = DateTimeFormatter.ofPattern("dd-MM-yyyy HH:mm:ss");
    private static final DateTimeFormatter DATE_FORMATTER = DateTimeFormatter.ofPattern("dd-MM-yyyy");

    private DateUtil() {
    }

    public static String formatDateTime(LocalDateTime dateTime) {
        return dateTime == null ? "N/A" : dateTime.format(DATE_TIME_FORMATTER);
    }

    public static String formatDate(LocalDate date) {
        return date == null ? "N/A" : date.format(DATE_FORMATTER);
    }

    public static LocalDate parseDate(String dateText) {
        if (!ValidationUtil.isNotBlank(dateText)) {
            throw new IllegalArgumentException("Date cannot be empty. Expected format: dd-MM-yyyy");
        }
        try {
            return LocalDate.parse(dateText.trim(), DATE_FORMATTER);
        } catch (DateTimeParseException e) {
            throw new IllegalArgumentException("Invalid date format. Expected dd-MM-yyyy.", e);
        }
    }

    public static String nowFormatted() {
        return LocalDateTime.now().format(DATE_TIME_FORMATTER);
    }
}
