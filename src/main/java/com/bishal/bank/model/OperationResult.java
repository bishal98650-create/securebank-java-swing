package com.bishal.bank.model;

public final class OperationResult {

    private final boolean successful;
    private final String message;

    public OperationResult(
            boolean successful,
            String message
    ) {
        this.successful = successful;
        this.message = message;
    }

    public boolean isSuccessful() {
        return successful;
    }

    public String getMessage() {
        return message;
    }

    public static OperationResult success(String message) {
        return new OperationResult(true, message);
    }

    public static OperationResult failure(String message) {
        return new OperationResult(false, message);
    }
}