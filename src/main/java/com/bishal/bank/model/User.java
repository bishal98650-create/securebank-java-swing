package com.bishal.bank.model;

public final class User {

    private final long userId;
    private final String fullName;
    private final String email;
    private final String phone;
    private final String passwordHash;
    private final String requestedAccountType;
    private final String role;
    private final String status;

    public User(
            long userId,
            String fullName,
            String email,
            String phone,
            String passwordHash,
            String requestedAccountType,
            String role,
            String status
    ) {
        this.userId = userId;
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
        this.passwordHash = passwordHash;
        this.requestedAccountType = requestedAccountType;
        this.role = role;
        this.status = status;
    }

    public long getUserId() {
        return userId;
    }

    public String getFullName() {
        return fullName;
    }

    public String getEmail() {
        return email;
    }

    public String getPhone() {
        return phone;
    }

    public String getPasswordHash() {
        return passwordHash;
    }

    public String getRequestedAccountType() {
        return requestedAccountType;
    }

    public String getRole() {
        return role;
    }

    public String getStatus() {
        return status;
    }
}