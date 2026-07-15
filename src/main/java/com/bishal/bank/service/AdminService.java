package com.bishal.bank.service;

import java.sql.SQLException;
import java.util.List;

import com.bishal.bank.dao.AdminDao;
import com.bishal.bank.model.OperationResult;
import com.bishal.bank.model.User;

public final class AdminService {

    private final AdminDao adminDao;
    private final AuditLogService auditLogService;

    public AdminService() {
        adminDao = new AdminDao();
        auditLogService = new AuditLogService();
    }

    public List<User> getPendingCustomers()
            throws SQLException {

        return adminDao.findPendingCustomers();
    }

    public OperationResult approveCustomer(
            long actorUserId,
            long customerUserId
    ) {
        if (customerUserId <= 0) {
            return OperationResult.failure(
                    "Invalid customer selected."
            );
        }

        try {
            String accountNumber =
                    adminDao.approveCustomer(
                            customerUserId
                    );

            auditLogService.record(
                    actorUserId,
                    "CUSTOMER_APPROVED",
                    "Approved customer user ID "
                            + customerUserId
                            + " and created account "
                            + accountNumber
            );

            return OperationResult.success(
                    "Customer approved successfully.\n"
                            + "Account Number: "
                            + accountNumber
            );

        } catch (SQLException exception) {
            return OperationResult.failure(
                    "Approval failed: "
                            + exception.getMessage()
            );
        }
    }

    public OperationResult rejectCustomer(
            long actorUserId,
            long customerUserId
    ) {
        if (customerUserId <= 0) {
            return OperationResult.failure(
                    "Invalid customer selected."
            );
        }

        try {
            boolean rejected =
                    adminDao.rejectCustomer(
                            customerUserId
                    );

            if (!rejected) {
                return OperationResult.failure(
                        "Customer is no longer pending."
                );
            }

            auditLogService.record(
                    actorUserId,
                    "CUSTOMER_REJECTED",
                    "Rejected customer registration "
                            + "with user ID "
                            + customerUserId
            );

            return OperationResult.success(
                    "Customer registration rejected."
            );

        } catch (SQLException exception) {
            return OperationResult.failure(
                    "Rejection failed: "
                            + exception.getMessage()
            );
        }
    }
}