package com.bishal.bank.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

import com.bishal.bank.config.DatabaseConnection;
import com.bishal.bank.model.AdminTransactionRecord;

public final class AdminTransactionDao {

    private static final String FIND_ALL_TRANSACTIONS_SQL = """
            SELECT
                t.reference_number,
                t.transaction_type,
                t.amount,
                t.transaction_status,
                t.description,
                t.created_at,

                sender_user.full_name
                    AS sender_name,

                sender_account.account_number
                    AS sender_account_number,

                receiver_user.full_name
                    AS receiver_name,

                receiver_account.account_number
                    AS receiver_account_number

            FROM transactions t

            LEFT JOIN accounts sender_account
                ON sender_account.account_id =
                   t.from_account_id

            LEFT JOIN users sender_user
                ON sender_user.user_id =
                   sender_account.user_id

            LEFT JOIN accounts receiver_account
                ON receiver_account.account_id =
                   t.to_account_id

            LEFT JOIN users receiver_user
                ON receiver_user.user_id =
                   receiver_account.user_id

            ORDER BY
                t.created_at DESC,
                t.reference_number DESC
            """;

    public List<AdminTransactionRecord>
    findAllTransactions() throws SQLException {

        List<AdminTransactionRecord> transactions =
                new ArrayList<>();

        try (
            Connection connection =
                    DatabaseConnection.getConnection();

            PreparedStatement statement =
                    connection.prepareStatement(
                            FIND_ALL_TRANSACTIONS_SQL
                    );

            ResultSet resultSet =
                    statement.executeQuery()
        ) {
            while (resultSet.next()) {

                Timestamp timestamp =
                        resultSet.getTimestamp(
                                "created_at"
                        );

                transactions.add(
                        new AdminTransactionRecord(
                                resultSet.getString(
                                        "reference_number"
                                ),
                                resultSet.getString(
                                        "transaction_type"
                                ),
                                resultSet.getString(
                                        "sender_name"
                                ),
                                resultSet.getString(
                                        "sender_account_number"
                                ),
                                resultSet.getString(
                                        "receiver_name"
                                ),
                                resultSet.getString(
                                        "receiver_account_number"
                                ),
                                resultSet.getBigDecimal(
                                        "amount"
                                ),
                                resultSet.getString(
                                        "transaction_status"
                                ),
                                resultSet.getString(
                                        "description"
                                ),
                                timestamp == null
                                        ? null
                                        : timestamp
                                                .toLocalDateTime()
                        )
                );
            }
        }

        return transactions;
    }
}