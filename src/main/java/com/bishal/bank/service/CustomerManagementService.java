package com.bishal.bank.service;

import java.sql.SQLException;
import java.util.List;

import com.bishal.bank.dao.CustomerManagementDao;
import com.bishal.bank.model.CustomerAccountRecord;
import com.bishal.bank.model.OperationResult;

public final class CustomerManagementService {

    private final CustomerManagementDao customerDao;
    private final AuditLogService auditLogService;

    public CustomerManagementService() {

        customerDao =
                new CustomerManagementDao();

        auditLogService =
                new AuditLogService();
    }

    public List<CustomerAccountRecord> getAllCustomers()
            throws SQLException {

        return customerDao.findAllCustomers();
    }

    public OperationResult blockCustomer(
            long actorUserId,
            long customerUserId
    ) {
        if (customerUserId <= 0) {
            return OperationResult.failure(
                    "Invalid customer selected."
            );
        }

        try {
            customerDao.blockCustomer(
                    customerUserId
            );

            auditLogService.record(
                    actorUserId,
                    "CUSTOMER_BLOCKED",
                    "Blocked customer and account "
                            + "for user ID "
                            + customerUserId
            );

            return OperationResult.success(
                    "Customer and bank account blocked successfully."
            );

        } catch (SQLException exception) {
            return OperationResult.failure(
                    "Block operation failed: "
                            + exception.getMessage()
            );
        }
    }

    public OperationResult unblockCustomer(
            long actorUserId,
            long customerUserId
    ) {
        if (customerUserId <= 0) {
            return OperationResult.failure(
                    "Invalid customer selected."
            );
        }

        try {
            customerDao.unblockCustomer(
                    customerUserId
            );

            auditLogService.record(
                    actorUserId,
                    "CUSTOMER_UNBLOCKED",
                    "Unblocked customer and account "
                            + "for user ID "
                            + customerUserId
            );

            return OperationResult.success(
                    "Customer and bank account unblocked successfully."
            );

        } catch (SQLException exception) {
            return OperationResult.failure(
                    "Unblock operation failed: "
                            + exception.getMessage()
            );
        }
    }
}