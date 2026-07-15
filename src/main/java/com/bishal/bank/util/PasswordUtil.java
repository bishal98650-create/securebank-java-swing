package com.bishal.bank.util;

import org.mindrot.jbcrypt.BCrypt;

public final class PasswordUtil {

    private PasswordUtil() {
    }

    public static String hashPassword(
            String plainPassword
    ) {
        return BCrypt.hashpw(
                plainPassword,
                BCrypt.gensalt(12)
        );
    }

    public static boolean verifyPassword(
            String plainPassword,
            String storedHash
    ) {
        if (
            plainPassword == null
            || storedHash == null
        ) {
            return false;
        }

        try {
            return BCrypt.checkpw(
                    plainPassword,
                    storedHash
            );

        } catch (IllegalArgumentException exception) {
            return false;
        }
    }
}