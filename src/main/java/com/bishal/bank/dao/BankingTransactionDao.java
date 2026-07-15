package com.bishal.bank.dao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.UUID;

import com.bishal.bank.config.DatabaseConnection;

public final class BankingTransactionDao {

    private static final String LOCK_ACCOUNT_SQL = """
            SELECT
                account_id,
                balance,
                account_status
            FROM accounts
            WHERE user_id = ?
            FOR UPDATE
            """;

    private static final String DEPOSIT_SQL = """
            UPDATE accounts
            SET balance = balance + ?,
                updated_at = CURRENT_TIMESTAMP
            WHERE account_id = ?
            """;

    private static final String WITHDRAW_SQL = """
            UPDATE accounts
            SET balance = balance - ?,
                updated_at = CURRENT_TIMESTAMP
            WHERE account_id = ?
            """;

    private static final String INSERT_TRANSACTION_SQL = """
            INSERT INTO transactions (
                reference_number,
                from_account_id,
                to_account_id,
                transaction_type,
                amount,
                transaction_status,
                description
            )
            VALUES (?, ?, ?, ?, ?, 'SUCCESS', ?)
            """;

    public BigDecimal deposit(
            long userId,
            BigDecimal amount
    ) throws SQLException {

        try (
            Connection connection =
                    DatabaseConnection.getConnection()
        ) {
            connection.setAutoCommit(false);

            try {
                LockedAccount account =
                        lockAccount(connection, userId);

                verifyActiveAccount(account);

                BigDecimal newBalance =
                        account.balance.add(amount);

                try (
                    PreparedStatement statement =
                            connection.prepareStatement(
                                    DEPOSIT_SQL
                            )
                ) {
                    statement.setBigDecimal(1, amount);
                    statement.setLong(
                            2,
                            account.accountId
                    );

                    if (statement.executeUpdate() != 1) {
                        throw new SQLException(
                                "Account balance could not be updated."
                        );
                    }
                }

                insertTransaction(
                        connection,
                        null,
                        account.accountId,
                        "DEPOSIT",
                        amount,
                        "Money deposited by customer"
                );

                connection.commit();

                return newBalance;

            } catch (SQLException exception) {
                rollback(connection, exception);
                throw exception;
            }
        }
    }

    public BigDecimal withdraw(
            long userId,
            BigDecimal amount
    ) throws SQLException {

        try (
            Connection connection =
                    DatabaseConnection.getConnection()
        ) {
            connection.setAutoCommit(false);

            try {
                LockedAccount account =
                        lockAccount(connection, userId);

                verifyActiveAccount(account);

                if (
                    account.balance.compareTo(amount) < 0
                ) {
                    throw new SQLException(
                            "Insufficient account balance."
                    );
                }

                BigDecimal newBalance =
                        account.balance.subtract(amount);

                try (
                    PreparedStatement statement =
                            connection.prepareStatement(
                                    WITHDRAW_SQL
                            )
                ) {
                    statement.setBigDecimal(1, amount);
                    statement.setLong(
                            2,
                            account.accountId
                    );

                    if (statement.executeUpdate() != 1) {
                        throw new SQLException(
                                "Account balance could not be updated."
                        );
                    }
                }

                insertTransaction(
                        connection,
                        account.accountId,
                        null,
                        "WITHDRAWAL",
                        amount,
                        "Money withdrawn by customer"
                );

                connection.commit();

                return newBalance;

            } catch (SQLException exception) {
                rollback(connection, exception);
                throw exception;
            }
        }
    }

    private LockedAccount lockAccount(
            Connection connection,
            long userId
    ) throws SQLException {

        try (
            PreparedStatement statement =
                    connection.prepareStatement(
                            LOCK_ACCOUNT_SQL
                    )
        ) {
            statement.setLong(1, userId);

            try (
                ResultSet resultSet =
                        statement.executeQuery()
            ) {
                if (!resultSet.next()) {
                    throw new SQLException(
                            "Bank account was not found."
                    );
                }

                return new LockedAccount(
                        resultSet.getLong("account_id"),
                        resultSet.getBigDecimal("balance"),
                        resultSet.getString(
                                "account_status"
                        )
                );
            }
        }
    }

    private void verifyActiveAccount(
            LockedAccount account
    ) throws SQLException {

        if (!"ACTIVE".equals(account.accountStatus)) {
            throw new SQLException(
                    "Only an active account can perform transactions."
            );
        }
    }

    private void insertTransaction(
            Connection connection,
            Long fromAccountId,
            Long toAccountId,
            String transactionType,
            BigDecimal amount,
            String description
    ) throws SQLException {

        try (
            PreparedStatement statement =
                    connection.prepareStatement(
                            INSERT_TRANSACTION_SQL
                    )
        ) {
            statement.setString(
                    1,
                    generateReferenceNumber()
            );

            if (fromAccountId == null) {
                statement.setNull(2, Types.BIGINT);
            } else {
                statement.setLong(2, fromAccountId);
            }

            if (toAccountId == null) {
                statement.setNull(3, Types.BIGINT);
            } else {
                statement.setLong(3, toAccountId);
            }

            statement.setString(4, transactionType);
            statement.setBigDecimal(5, amount);
            statement.setString(6, description);

            statement.executeUpdate();
        }
    }

    private String generateReferenceNumber() {

        String randomPart =
                UUID.randomUUID()
                        .toString()
                        .replace("-", "")
                        .substring(0, 20)
                        .toUpperCase();

        return "TXN" + randomPart;
    }

    private void rollback(
            Connection connection,
            SQLException originalException
    ) {
        try {
            connection.rollback();

        } catch (SQLException rollbackException) {
            originalException.addSuppressed(
                    rollbackException
            );
        }
    }

    private static final class LockedAccount {

        private final long accountId;
        private final BigDecimal balance;
        private final String accountStatus;

        private LockedAccount(
                long accountId,
                BigDecimal balance,
                String accountStatus
        ) {
            this.accountId = accountId;
            this.balance = balance;
            this.accountStatus = accountStatus;
        }
    }
}