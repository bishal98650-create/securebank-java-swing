package com.bishal.bank.model;

import java.math.BigDecimal;

public final class CustomerAccountRecord {

    private final long userId;
    private final String fullName;
    private final String email;
    private final String phone;
    private final String accountNumber;
    private final String accountType;
    private final BigDecimal balance;
    private final String userStatus;
    private final String accountStatus;

    public CustomerAccountRecord(
            long userId,
            String fullName,
            String email,
            String phone,
            String accountNumber,
            String accountType,
            BigDecimal balance,
            String userStatus,
            String accountStatus
    ) {
        this.userId = userId;
        this.fullName = fullName;
        this.email = email;
        this.phone = phone;
        this.accountNumber = accountNumber;
        this.accountType = accountType;
        this.balance = balance;
        this.userStatus = userStatus;
        this.accountStatus = accountStatus;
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

    public String getAccountNumber() {
        return accountNumber;
    }

    public String getAccountType() {
        return accountType;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public String getUserStatus() {
        return userStatus;
    }

    public String getAccountStatus() {
        return accountStatus;
    }
}