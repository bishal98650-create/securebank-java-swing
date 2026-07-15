package com.bishal.bank.dao;

import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.UUID;

import com.bishal.bank.config.DatabaseConnection;

public final class TransferDao {

    private static final String FIND_SENDER_SQL = """
            SELECT account_id
            FROM accounts
            WHERE user_id = ?
            """;

    private static final String FIND_RECEIVER_SQL = """
            SELECT account_id
            FROM accounts
            WHERE account_number = ?
            """;

    private static final String LOCK_ACCOUNTS_SQL = """
            SELECT
                account_id,
                account_number,
                balance,
                account_status
            FROM accounts
            WHERE account_id IN (?, ?)
            ORDER BY account_id
            FOR UPDATE
            """;

    private static final String DEBIT_SQL = """
            UPDATE accounts
            SET balance = balance - ?,
                updated_at = CURRENT_TIMESTAMP
            WHERE account_id = ?
            """;

    private static final String CREDIT_SQL = """
            UPDATE accounts
            SET balance = balance + ?,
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
            VALUES (?, ?, ?, 'TRANSFER', ?, 'SUCCESS', ?)
            """;

    public String transfer(
            long senderUserId,
            String receiverAccountNumber,
            BigDecimal amount
    ) throws SQLException {

        Connection connection = null;

        try {
            connection =
                    DatabaseConnection.getConnection();

            connection.setAutoCommit(false);

            long senderAccountId =
                    findSenderAccountId(
                            connection,
                            senderUserId
                    );

            long receiverAccountId =
                    findReceiverAccountId(
                            connection,
                            receiverAccountNumber
                    );

            if (senderAccountId == receiverAccountId) {
                throw new SQLException(
                        "You cannot transfer money to your own account."
                );
            }

            LockedAccounts lockedAccounts =
                    lockAccounts(
                            connection,
                            senderAccountId,
                            receiverAccountId
                    );

            AccountData sender =
                    lockedAccounts.findById(
                            senderAccountId
                    );

            AccountData receiver =
                    lockedAccounts.findById(
                            receiverAccountId
                    );

            verifyActiveAccount(sender, "Sender");
            verifyActiveAccount(receiver, "Receiver");

            if (sender.balance.compareTo(amount) < 0) {
                throw new SQLException(
                        "Insufficient account balance."
                );
            }

            updateBalance(
                    connection,
                    DEBIT_SQL,
                    amount,
                    senderAccountId
            );

            updateBalance(
                    connection,
                    CREDIT_SQL,
                    amount,
                    receiverAccountId
            );

            String referenceNumber =
                    generateReferenceNumber();

            insertTransaction(
                    connection,
                    referenceNumber,
                    senderAccountId,
                    receiverAccountId,
                    amount,
                    sender.accountNumber,
                    receiver.accountNumber
            );

            connection.commit();

            return referenceNumber;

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

    private long findSenderAccountId(
            Connection connection,
            long userId
    ) throws SQLException {

        try (
            PreparedStatement statement =
                    connection.prepareStatement(
                            FIND_SENDER_SQL
                    )
        ) {
            statement.setLong(1, userId);

            try (
                ResultSet resultSet =
                        statement.executeQuery()
            ) {
                if (!resultSet.next()) {
                    throw new SQLException(
                            "Sender bank account was not found."
                    );
                }

                return resultSet.getLong("account_id");
            }
        }
    }

    private long findReceiverAccountId(
            Connection connection,
            String accountNumber
    ) throws SQLException {

        try (
            PreparedStatement statement =
                    connection.prepareStatement(
                            FIND_RECEIVER_SQL
                    )
        ) {
            statement.setString(
                    1,
                    accountNumber
            );

            try (
                ResultSet resultSet =
                        statement.executeQuery()
            ) {
                if (!resultSet.next()) {
                    throw new SQLException(
                            "Receiver account number was not found."
                    );
                }

                return resultSet.getLong("account_id");
            }
        }
    }

    private LockedAccounts lockAccounts(
            Connection connection,
            long firstAccountId,
            long secondAccountId
    ) throws SQLException {

        try (
            PreparedStatement statement =
                    connection.prepareStatement(
                            LOCK_ACCOUNTS_SQL
                    )
        ) {
            statement.setLong(1, firstAccountId);
            statement.setLong(2, secondAccountId);

            try (
                ResultSet resultSet =
                        statement.executeQuery()
            ) {
                AccountData first = null;
                AccountData second = null;

                while (resultSet.next()) {

                    AccountData account =
                            new AccountData(
                                    resultSet.getLong(
                                            "account_id"
                                    ),
                                    resultSet.getString(
                                            "account_number"
                                    ),
                                    resultSet.getBigDecimal(
                                            "balance"
                                    ),
                                    resultSet.getString(
                                            "account_status"
                                    )
                            );

                    if (first == null) {
                        first = account;
                    } else {
                        second = account;
                    }
                }

                if (first == null || second == null) {
                    throw new SQLException(
                            "Both bank accounts could not be locked."
                    );
                }

                return new LockedAccounts(
                        first,
                        second
                );
            }
        }
    }

    private void verifyActiveAccount(
            AccountData account,
            String accountRole
    ) throws SQLException {

        if (!"ACTIVE".equals(account.accountStatus)) {
            throw new SQLException(
                    accountRole
                            + " account is not active."
            );
        }
    }

    private void updateBalance(
            Connection connection,
            String sql,
            BigDecimal amount,
            long accountId
    ) throws SQLException {

        try (
            PreparedStatement statement =
                    connection.prepareStatement(sql)
        ) {
            statement.setBigDecimal(1, amount);
            statement.setLong(2, accountId);

            if (statement.executeUpdate() != 1) {
                throw new SQLException(
                        "Account balance could not be updated."
                );
            }
        }
    }

    private void insertTransaction(
            Connection connection,
            String referenceNumber,
            long senderAccountId,
            long receiverAccountId,
            BigDecimal amount,
            String senderAccountNumber,
            String receiverAccountNumber
    ) throws SQLException {

        String description =
                "Transfer from "
                        + senderAccountNumber
                        + " to "
                        + receiverAccountNumber;

        try (
            PreparedStatement statement =
                    connection.prepareStatement(
                            INSERT_TRANSACTION_SQL
                    )
        ) {
            statement.setString(
                    1,
                    referenceNumber
            );

            statement.setLong(
                    2,
                    senderAccountId
            );

            statement.setLong(
                    3,
                    receiverAccountId
            );

            statement.setBigDecimal(
                    4,
                    amount
            );

            statement.setString(
                    5,
                    description
            );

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

        return "TRF" + randomPart;
    }

    private static final class LockedAccounts {

        private final AccountData first;
        private final AccountData second;

        private LockedAccounts(
                AccountData first,
                AccountData second
        ) {
            this.first = first;
            this.second = second;
        }

        private AccountData findById(
                long accountId
        ) {
            if (first.accountId == accountId) {
                return first;
            }

            return second;
        }
    }

    private static final class AccountData {

        private final long accountId;
        private final String accountNumber;
        private final BigDecimal balance;
        private final String accountStatus;

        private AccountData(
                long accountId,
                String accountNumber,
                BigDecimal balance,
                String accountStatus
        ) {
            this.accountId = accountId;
            this.accountNumber = accountNumber;
            this.balance = balance;
            this.accountStatus = accountStatus;
        }
    }
}