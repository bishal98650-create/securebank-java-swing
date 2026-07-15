package com.bishal.bank.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

import com.bishal.bank.config.DatabaseConnection;
import com.bishal.bank.model.TransactionRecord;

public final class TransactionHistoryDao {

    private static final String FIND_HISTORY_SQL = """
            SELECT
                t.reference_number,
                t.transaction_type,

                CASE
                    WHEN t.from_account_id = my_account.account_id
                    THEN 'DEBIT'
                    ELSE 'CREDIT'
                END AS direction,

                CASE
                    WHEN t.transaction_type IN (
                        'DEPOSIT',
                        'WITHDRAWAL'
                    )
                    THEN 'SELF'

                    WHEN t.from_account_id =
                         my_account.account_id
                    THEN COALESCE(
                        receiver_account.account_number,
                        '-'
                    )

                    ELSE COALESCE(
                        sender_account.account_number,
                        '-'
                    )
                END AS counterparty_account,

                t.amount,
                t.transaction_status,
                t.description,
                t.created_at

            FROM accounts my_account

            INNER JOIN transactions t
                ON t.from_account_id =
                   my_account.account_id
                OR t.to_account_id =
                   my_account.account_id

            LEFT JOIN accounts sender_account
                ON sender_account.account_id =
                   t.from_account_id

            LEFT JOIN accounts receiver_account
                ON receiver_account.account_id =
                   t.to_account_id

            WHERE my_account.user_id = ?

            ORDER BY
                t.created_at DESC,
                t.reference_number DESC
            """;

    public List<TransactionRecord> findByUserId(
            long userId
    ) throws SQLException {

        List<TransactionRecord> transactions =
                new ArrayList<>();

        try (
            Connection connection =
                    DatabaseConnection.getConnection();

            PreparedStatement statement =
                    connection.prepareStatement(
                            FIND_HISTORY_SQL
                    )
        ) {
            statement.setLong(1, userId);

            try (
                ResultSet resultSet =
                        statement.executeQuery()
            ) {
                while (resultSet.next()) {

                    Timestamp timestamp =
                            resultSet.getTimestamp(
                                    "created_at"
                            );

                    transactions.add(
                            new TransactionRecord(
                                    resultSet.getString(
                                            "reference_number"
                                    ),
                                    resultSet.getString(
                                            "transaction_type"
                                    ),
                                    resultSet.getString(
                                            "direction"
                                    ),
                                    resultSet.getString(
                                            "counterparty_account"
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
        }

        return transactions;
    }
}