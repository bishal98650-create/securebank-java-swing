package com.bishal.bank.model;

import java.math.BigDecimal;

public final class Account {

    private final long accountId;
    private final long userId;
    private final String accountNumber;
    private final String accountType;
    private final BigDecimal balance;
    private final String accountStatus;

    public Account(
            long accountId,
            long userId,
            String accountNumber,
            String accountType,
            BigDecimal balance,
            String accountStatus
    ) {
        this.accountId = accountId;
        this.userId = userId;
        this.accountNumber = accountNumber;
        this.accountType = accountType;
        this.balance = balance;
        this.accountStatus = accountStatus;
    }

    public long getAccountId() {
        return accountId;
    }

    public long getUserId() {
        return userId;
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

    public String getAccountStatus() {
        return accountStatus;
    }
}