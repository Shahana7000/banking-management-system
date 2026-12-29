package com.shahana.banking.Util;

import java.util.List;

/**
 * Utility class for consistent console output formatting.
 */
public final class ConsolePrinter {
    private static final String DIVIDER = "----------------------------------------";

    private ConsolePrinter() {
    }

    public static void printHeader(String title) {
        System.out.println();
        System.out.println("===== " + title + " =====");
    }

    public static void printSection(String title) {
        System.out.println();
        System.out.println("--- " + title + " ---");
    }

    public static void printDivider() {
        System.out.println(DIVIDER);
    }

    public static void printSuccess(String message) {
        System.out.println("[SUCCESS] " + message);
    }

    public static void printError(String message) {
        System.out.println("Error: " + message);
    }

    public static void printInfo(String message) {
        System.out.println(message);
    }

    public static void printKeyValue(String label, Object value) {
        System.out.printf("%-22s: %s%n", label, value);
    }

    public static void printList(List<?> items, String emptyMessage) {
        if (items == null || items.isEmpty()) {
            System.out.println(emptyMessage);
            return;
        }
        for (Object item : items) {
            System.out.println(item);
        }
    }
}
