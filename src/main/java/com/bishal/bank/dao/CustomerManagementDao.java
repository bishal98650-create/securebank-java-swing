package com.bishal.bank.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

import com.bishal.bank.config.DatabaseConnection;
import com.bishal.bank.model.CustomerAccountRecord;

public final class CustomerManagementDao {

    private static final String FIND_ALL_CUSTOMERS_SQL = """
            SELECT
                u.user_id,
                u.full_name,
                u.email,
                u.phone,
                u.status AS user_status,
                a.account_number,
                a.account_type,
                a.balance,
                a.account_status
            FROM users u
            LEFT JOIN accounts a
                ON a.user_id = u.user_id
            WHERE u.role = 'CUSTOMER'
            ORDER BY u.created_at DESC
            """;

    private static final String LOCK_CUSTOMER_SQL = """
            SELECT
                u.status AS user_status,
                a.account_status
            FROM users u
            INNER JOIN accounts a
                ON a.user_id = u.user_id
            WHERE u.user_id = ?
              AND u.role = 'CUSTOMER'
            FOR UPDATE
            """;

    private static final String BLOCK_USER_SQL = """
            UPDATE users
            SET status = 'BLOCKED',
                updated_at = CURRENT_TIMESTAMP
            WHERE user_id = ?
              AND role = 'CUSTOMER'
              AND status = 'ACTIVE'
            """;

    private static final String BLOCK_ACCOUNT_SQL = """
            UPDATE accounts
            SET account_status = 'BLOCKED',
                updated_at = CURRENT_TIMESTAMP
            WHERE user_id = ?
              AND account_status = 'ACTIVE'
            """;

    private static final String UNBLOCK_USER_SQL = """
            UPDATE users
            SET status = 'ACTIVE',
                updated_at = CURRENT_TIMESTAMP
            WHERE user_id = ?
              AND role = 'CUSTOMER'
              AND status = 'BLOCKED'
            """;

    private static final String UNBLOCK_ACCOUNT_SQL = """
            UPDATE accounts
            SET account_status = 'ACTIVE',
                updated_at = CURRENT_TIMESTAMP
            WHERE user_id = ?
              AND account_status = 'BLOCKED'
            """;

    public List<CustomerAccountRecord> findAllCustomers()
            throws SQLException {

        List<CustomerAccountRecord> customers =
                new ArrayList<>();

        try (
            Connection connection =
                    DatabaseConnection.getConnection();

            PreparedStatement statement =
                    connection.prepareStatement(
                            FIND_ALL_CUSTOMERS_SQL
                    );

            ResultSet resultSet =
                    statement.executeQuery()
        ) {
            while (resultSet.next()) {

                customers.add(
                        new CustomerAccountRecord(
                                resultSet.getLong("user_id"),
                                resultSet.getString("full_name"),
                                resultSet.getString("email"),
                                resultSet.getString("phone"),
                                resultSet.getString("account_number"),
                                resultSet.getString("account_type"),
                                resultSet.getBigDecimal("balance"),
                                resultSet.getString("user_status"),
                                resultSet.getString("account_status")
                        )
                );
            }
        }

        return customers;
    }

    public void blockCustomer(
            long userId
    ) throws SQLException {

        changeCustomerAccess(
                userId,
                true
        );
    }

    public void unblockCustomer(
            long userId
    ) throws SQLException {

        changeCustomerAccess(
                userId,
                false
        );
    }

    private void changeCustomerAccess(
            long userId,
            boolean block
    ) throws SQLException {

        Connection connection = null;

        try {
            connection =
                    DatabaseConnection.getConnection();

            connection.setAutoCommit(false);

            verifyCustomerState(
                    connection,
                    userId,
                    block
            );

            String userSql =
                    block
                            ? BLOCK_USER_SQL
                            : UNBLOCK_USER_SQL;

            String accountSql =
                    block
                            ? BLOCK_ACCOUNT_SQL
                            : UNBLOCK_ACCOUNT_SQL;

            int updatedUsers =
                    executeUpdate(
                            connection,
                            userSql,
                            userId
                    );

            int updatedAccounts =
                    executeUpdate(
                            connection,
                            accountSql,
                            userId
                    );

            if (
                updatedUsers != 1
                || updatedAccounts != 1
            ) {
                throw new SQLException(
                        block
                                ? "Customer could not be blocked."
                                : "Customer could not be unblocked."
                );
            }

            connection.commit();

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

    private void verifyCustomerState(
            Connection connection,
            long userId,
            boolean block
    ) throws SQLException {

        try (
            PreparedStatement statement =
                    connection.prepareStatement(
                            LOCK_CUSTOMER_SQL
                    )
        ) {
            statement.setLong(1, userId);

            try (
                ResultSet resultSet =
                        statement.executeQuery()
            ) {
                if (!resultSet.next()) {
                    throw new SQLException(
                            "Approved customer account was not found."
                    );
                }

                String userStatus =
                        resultSet.getString(
                                "user_status"
                        );

                String accountStatus =
                        resultSet.getString(
                                "account_status"
                        );

                if (block) {

                    if (
                        !"ACTIVE".equals(userStatus)
                        || !"ACTIVE".equals(accountStatus)
                    ) {
                        throw new SQLException(
                                "Only an active customer can be blocked."
                        );
                    }

                } else {

                    if (
                        !"BLOCKED".equals(userStatus)
                        || !"BLOCKED".equals(accountStatus)
                    ) {
                        throw new SQLException(
                                "Only a blocked customer can be unblocked."
                        );
                    }
                }
            }
        }
    }

    private int executeUpdate(
            Connection connection,
            String sql,
            long userId
    ) throws SQLException {

        try (
            PreparedStatement statement =
                    connection.prepareStatement(sql)
        ) {
            statement.setLong(1, userId);

            return statement.executeUpdate();
        }
    }
}