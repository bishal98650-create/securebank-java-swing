package com.bishal.bank.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import com.bishal.bank.config.DatabaseConnection;
import com.bishal.bank.model.Account;

public final class AccountDao {

    private static final String FIND_BY_USER_ID_SQL = """
            SELECT
                account_id,
                user_id,
                account_number,
                account_type,
                balance,
                account_status
            FROM accounts
            WHERE user_id = ?
            """;

    public Account findByUserId(
            long userId
    ) throws SQLException {

        try (
            Connection connection =
                    DatabaseConnection.getConnection();

            PreparedStatement statement =
                    connection.prepareStatement(
                            FIND_BY_USER_ID_SQL
                    )
        ) {
            statement.setLong(1, userId);

            try (
                ResultSet resultSet =
                        statement.executeQuery()
            ) {
                if (!resultSet.next()) {
                    return null;
                }

                return new Account(
                        resultSet.getLong("account_id"),
                        resultSet.getLong("user_id"),
                        resultSet.getString("account_number"),
                        resultSet.getString("account_type"),
                        resultSet.getBigDecimal("balance"),
                        resultSet.getString("account_status")
                );
            }
        }
    }
}