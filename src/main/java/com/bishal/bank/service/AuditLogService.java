package com.bishal.bank.service;

import java.sql.SQLException;
import java.util.List;

import com.bishal.bank.dao.AuditLogDao;
import com.bishal.bank.model.AuditLogRecord;

public final class AuditLogService {

    private final AuditLogDao auditLogDao;

    public AuditLogService() {
        auditLogDao = new AuditLogDao();
    }

    public void record(
            long actorUserId,
            String action,
            String details
    ) {
        try {
            auditLogDao.insertLog(
                    actorUserId,
                    action,
                    details
            );

        } catch (SQLException exception) {
            System.err.println(
                    "Audit log could not be saved: "
                            + exception.getMessage()
            );
        }
    }

    public List<AuditLogRecord> getAllLogs()
            throws SQLException {

        return auditLogDao.findAllLogs();
    }
}