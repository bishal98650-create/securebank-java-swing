package com.bishal.bank.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public final class TransactionRecord {

    private final String referenceNumber;
    private final String transactionType;
    private final String direction;
    private final String counterpartyAccount;
    private final BigDecimal amount;
    private final String transactionStatus;
    private final String description;
    private final LocalDateTime createdAt;

    public TransactionRecord(
            String referenceNumber,
            String transactionType,
            String direction,
            String counterpartyAccount,
            BigDecimal amount,
            String transactionStatus,
            String description,
            LocalDateTime createdAt
    ) {
        this.referenceNumber = referenceNumber;
        this.transactionType = transactionType;
        this.direction = direction;
        this.counterpartyAccount = counterpartyAccount;
        this.amount = amount;
        this.transactionStatus = transactionStatus;
        this.description = description;
        this.createdAt = createdAt;
    }

    public String getReferenceNumber() {
        return referenceNumber;
    }

    public String getTransactionType() {
        return transactionType;
    }

    public String getDirection() {
        return direction;
    }

    public String getCounterpartyAccount() {
        return counterpartyAccount;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getTransactionStatus() {
        return transactionStatus;
    }

    public String getDescription() {
        return description;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}