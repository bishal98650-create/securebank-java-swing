package com.bishal.bank.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

public final class AdminTransactionRecord {

    private final String referenceNumber;
    private final String transactionType;
    private final String senderName;
    private final String senderAccount;
    private final String receiverName;
    private final String receiverAccount;
    private final BigDecimal amount;
    private final String status;
    private final String description;
    private final LocalDateTime createdAt;

    public AdminTransactionRecord(
            String referenceNumber,
            String transactionType,
            String senderName,
            String senderAccount,
            String receiverName,
            String receiverAccount,
            BigDecimal amount,
            String status,
            String description,
            LocalDateTime createdAt
    ) {
        this.referenceNumber = referenceNumber;
        this.transactionType = transactionType;
        this.senderName = senderName;
        this.senderAccount = senderAccount;
        this.receiverName = receiverName;
        this.receiverAccount = receiverAccount;
        this.amount = amount;
        this.status = status;
        this.description = description;
        this.createdAt = createdAt;
    }

    public String getReferenceNumber() {
        return referenceNumber;
    }

    public String getTransactionType() {
        return transactionType;
    }

    public String getSenderName() {
        return senderName;
    }

    public String getSenderAccount() {
        return senderAccount;
    }

    public String getReceiverName() {
        return receiverName;
    }

    public String getReceiverAccount() {
        return receiverAccount;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getStatus() {
        return status;
    }

    public String getDescription() {
        return description;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}