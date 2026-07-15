package com.bishal.bank.util;

import java.util.regex.Pattern;

public final class ValidationUtil {

    private static final Pattern NAME_PATTERN =
            Pattern.compile(
                    "^[\\p{L} .'-]{3,100}$"
            );

    private static final Pattern EMAIL_PATTERN =
            Pattern.compile(
                    "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$"
            );

    private static final Pattern PHONE_PATTERN =
            Pattern.compile(
                    "^[0-9]{10}$"
            );

    private ValidationUtil() {
        // Utility class; object creation is not required.
    }

    public static String normalizeEmail(
            String email
    ) {
        if (email == null) {
            return "";
        }

        return email.trim().toLowerCase();
    }

    public static boolean isValidName(
            String name
    ) {
        return name != null
                && NAME_PATTERN
                        .matcher(name.trim())
                        .matches();
    }

    public static boolean isValidEmail(
            String email
    ) {
        return email != null
                && EMAIL_PATTERN
                        .matcher(normalizeEmail(email))
                        .matches();
    }

    public static boolean isValidPhone(
            String phone
    ) {
        return phone != null
                && PHONE_PATTERN
                        .matcher(phone.trim())
                        .matches();
    }

    public static boolean isStrongPassword(
            String password
    ) {
        if (
            password == null
            || password.length() < 8
        ) {
            return false;
        }

        boolean hasUppercase = false;
        boolean hasLowercase = false;
        boolean hasDigit = false;
        boolean hasSpecialCharacter = false;

        for (char character : password.toCharArray()) {

            if (Character.isUpperCase(character)) {
                hasUppercase = true;

            } else if (Character.isLowerCase(character)) {
                hasLowercase = true;

            } else if (Character.isDigit(character)) {
                hasDigit = true;

            } else {
                hasSpecialCharacter = true;
            }
        }

        return hasUppercase
                && hasLowercase
                && hasDigit
                && hasSpecialCharacter;
    }
}