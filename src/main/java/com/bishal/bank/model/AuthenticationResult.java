package com.bishal.bank.model;

public final class AuthenticationResult {

    private final boolean successful;
    private final String message;
    private final User user;

    public AuthenticationResult(
            boolean successful,
            String message,
            User user
    ) {
        this.successful = successful;
        this.message = message;
        this.user = user;
    }

    public boolean isSuccessful() {
        return successful;
    }

    public String getMessage() {
        return message;
    }

    public User getUser() {
        return user;
    }

    public static AuthenticationResult success(
            String message,
            User user
    ) {
        return new AuthenticationResult(
                true,
                message,
                user
        );
    }

    public static AuthenticationResult failure(
            String message
    ) {
        return new AuthenticationResult(
                false,
                message,
                null
        );
    }
}