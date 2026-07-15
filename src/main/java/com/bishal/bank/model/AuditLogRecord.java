package com.bishal.bank.model;

import java.time.LocalDateTime;

public final class AuditLogRecord {

    private final long auditId;
    private final String actorName;
    private final String actorEmail;
    private final String action;
    private final String details;
    private final LocalDateTime createdAt;

    public AuditLogRecord(
            long auditId,
            String actorName,
            String actorEmail,
            String action,
            String details,
            LocalDateTime createdAt
    ) {
        this.auditId = auditId;
        this.actorName = actorName;
        this.actorEmail = actorEmail;
        this.action = action;
        this.details = details;
        this.createdAt = createdAt;
    }

    public long getAuditId() {
        return auditId;
    }

    public String getActorName() {
        return actorName;
    }

    public String getActorEmail() {
        return actorEmail;
    }

    public String getAction() {
        return action;
    }

    public String getDetails() {
        return details;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
}