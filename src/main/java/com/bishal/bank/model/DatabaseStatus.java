package com.bishal.bank.model;

public final class DatabaseStatus {

    private final boolean successful;

    private final String message;

    private final String databaseName;

    private final String serverVersion;

    private final String serverTime;

    public DatabaseStatus(
            boolean successful,
            String message,
            String databaseName,
            String serverVersion,
            String serverTime
    ) {

        this.successful = successful;
        this.message = message;
        this.databaseName = databaseName;
        this.serverVersion = serverVersion;
        this.serverTime = serverTime;
    }

    public boolean isSuccessful() {
        return successful;
    }

    public String getMessage() {
        return message;
    }

    public String getDatabaseName() {
        return databaseName;
    }

    public String getServerVersion() {
        return serverVersion;
    }

    public String getServerTime() {
        return serverTime;
    }
}