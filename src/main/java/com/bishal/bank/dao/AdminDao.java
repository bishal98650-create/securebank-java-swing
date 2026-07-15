package com.bishal.bank.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

import com.bishal.bank.config.DatabaseConnection;
import com.bishal.bank.model.User;

public final class AdminDao {

    private static final String FIND_PENDING_CUSTOMERS_SQL = """
            SELECT
                user_id,
                full_name,
                email,
                phone,
                password_hash,
                requested_account_type,
                role,
                status
            FROM users
            WHERE role = 'CUSTOMER'
              AND status = 'PENDING'
            ORDER BY created_at ASC
            """;

    private static final String FIND_CUSTOMER_FOR_APPROVAL_SQL = """
            SELECT
                requested_account_type,
                status
            FROM users
            WHERE user_id = ?
              AND role = 'CUSTOMER'
            FOR UPDATE
            """;

    private static final String CREATE_ACCOUNT_SQL = """
            INSERT INTO accounts (
                user_id,
                account_number,
                account_type,
                balance,
                account_status
            )
            VALUES (?, ?, ?, 0.00, 'ACTIVE')
            """;

    private static final String APPROVE_CUSTOMER_SQL = """
            UPDATE users
            SET status = 'ACTIVE',
                updated_at = CURRENT_TIMESTAMP
            WHERE user_id = ?
              AND status = 'PENDING'
            """;

    private static final String REJECT_CUSTOMER_SQL = """
            UPDATE users
            SET status = 'REJECTED',
                updated_at = CURRENT_TIMESTAMP
            WHERE user_id = ?
              AND role = 'CUSTOMER'
              AND status = 'PENDING'
            """;

    public List<User> findPendingCustomers()
            throws SQLException {

        List<User> customers = new ArrayList<>();

        try (
            Connection connection =
                    DatabaseConnection.getConnection();

            PreparedStatement statement =
                    connection.prepareStatement(
                            FIND_PENDING_CUSTOMERS_SQL
                    );

            ResultSet resultSet =
                    statement.executeQuery()
        ) {
            while (resultSet.next()) {

                customers.add(
                        new User(
                                resultSet.getLong("user_id"),
                                resultSet.getString("full_name"),
                                resultSet.getString("email"),
                                resultSet.getString("phone"),
                                resultSet.getString("password_hash"),
                                resultSet.getString(
                                        "requested_account_type"
                                ),
                                resultSet.getString("role"),
                                resultSet.getString("status")
                        )
                );
            }
        }

        return customers;
    }

    public String approveCustomer(
            long userId
    ) throws SQLException {

        Connection connection = null;

        try {
            connection =
                    DatabaseConnection.getConnection();

            connection.setAutoCommit(false);

            String accountType;

            try (
                PreparedStatement statement =
                        connection.prepareStatement(
                                FIND_CUSTOMER_FOR_APPROVAL_SQL
                        )
            ) {
                statement.setLong(1, userId);

                try (
                    ResultSet resultSet =
                            statement.executeQuery()
                ) {
                    if (!resultSet.next()) {
                        throw new SQLException(
                                "Customer record was not found."
                        );
                    }

                    String status =
                            resultSet.getString("status");

                    if (!"PENDING".equals(status)) {
                        throw new SQLException(
                                "Customer is no longer pending."
                        );
                    }

                    accountType =
                            resultSet.getString(
                                    "requested_account_type"
                            );
                }
            }

            String accountNumber =
                    generateAccountNumber();

            try (
                PreparedStatement statement =
                        connection.prepareStatement(
                                CREATE_ACCOUNT_SQL
                        )
            ) {
                statement.setLong(1, userId);
                statement.setString(2, accountNumber);
                statement.setString(3, accountType);

                statement.executeUpdate();
            }

            try (
                PreparedStatement statement =
                        connection.prepareStatement(
                                APPROVE_CUSTOMER_SQL
                        )
            ) {
                statement.setLong(1, userId);

                int updatedRows =
                        statement.executeUpdate();

                if (updatedRows != 1) {
                    throw new SQLException(
                            "Customer approval could not be completed."
                    );
                }
            }

            connection.commit();

            return accountNumber;

        } catch (SQLException exception) {

            if (connection != null) {
                try {
                    connection.rollback();
                } catch (SQLException rollbackException) {
                    exception.addSuppressed(
                            rollbackException
                    );
                }
            }

            throw exception;

        } finally {

            if (connection != null) {
                try {
                    connection.setAutoCommit(true);
                    connection.close();
                } catch (SQLException closeException) {
                    System.err.println(
                            "Connection closing failed: "
                                    + closeException.getMessage()
                    );
                }
            }
        }
    }

    public boolean rejectCustomer(
            long userId
    ) throws SQLException {

        try (
            Connection connection =
                    DatabaseConnection.getConnection();

            PreparedStatement statement =
                    connection.prepareStatement(
                            REJECT_CUSTOMER_SQL
                    )
        ) {
            statement.setLong(1, userId);

            return statement.executeUpdate() == 1;
        }
    }

    private String generateAccountNumber() {

        String randomValue =
                UUID.randomUUID()
                        .toString()
                        .replace("-", "")
                        .substring(0, 16)
                        .toUpperCase();

        return "SB" + randomValue;
    }
}