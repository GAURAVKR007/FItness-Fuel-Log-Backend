package com.ffl.backend.shared.util;

public final class ValidationUtils {

    private ValidationUtils() {
    }

    public static void requirePositive(double value, String message) {

        if (value <= 0) {
            throw new IllegalArgumentException(message);
        }
    }

    public static void requireNonNegative(double value, String message) {

        if (value < 0) {
            throw new IllegalArgumentException(message);
        }
    }

    public static void requireNotBlank(String value, String message) {

        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(message);
        }
    }

}