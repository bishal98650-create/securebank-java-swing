package com.bishal.bank.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import com.bishal.bank.config.DatabaseConnection;
import com.bishal.bank.model.User;

public final class ProfileDao {

    private static final String FIND_PROFILE_SQL = """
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
            WHERE user_id = ?
              AND role = 'CUSTOMER'
            """;

    private static final String PHONE_EXISTS_SQL = """
            SELECT 1
            FROM users
            WHERE phone = ?
              AND user_id <> ?
            """;

    private static final String UPDATE_PROFILE_SQL = """
            UPDATE users
            SET full_name = ?,
                phone = ?,
                updated_at = CURRENT_TIMESTAMP
            WHERE user_id = ?
              AND role = 'CUSTOMER'
            """;

    private static final String UPDATE_PASSWORD_SQL = """
            UPDATE users
            SET password_hash = ?,
                updated_at = CURRENT_TIMESTAMP
            WHERE user_id = ?
              AND role = 'CUSTOMER'
            """;

    public User findByUserId(
            long userId
    ) throws SQLException {

        try (
            Connection connection =
                    DatabaseConnection.getConnection();

            PreparedStatement statement =
                    connection.prepareStatement(
                            FIND_PROFILE_SQL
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

                return new User(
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
                );
            }
        }
    }

    public boolean phoneExistsForAnotherUser(
            String phone,
            long userId
    ) throws SQLException {

        try (
            Connection connection =
                    DatabaseConnection.getConnection();

            PreparedStatement statement =
                    connection.prepareStatement(
                            PHONE_EXISTS_SQL
                    )
        ) {
            statement.setString(1, phone);
            statement.setLong(2, userId);

            try (
                ResultSet resultSet =
                        statement.executeQuery()
            ) {
                return resultSet.next();
            }
        }
    }

    public boolean updateProfile(
            long userId,
            String fullName,
            String phone
    ) throws SQLException {

        try (
            Connection connection =
                    DatabaseConnection.getConnection();

            PreparedStatement statement =
                    connection.prepareStatement(
                            UPDATE_PROFILE_SQL
                    )
        ) {
            statement.setString(1, fullName);
            statement.setString(2, phone);
            statement.setLong(3, userId);

            return statement.executeUpdate() == 1;
        }
    }

    public boolean updatePassword(
            long userId,
            String passwordHash
    ) throws SQLException {

        try (
            Connection connection =
                    DatabaseConnection.getConnection();

            PreparedStatement statement =
                    connection.prepareStatement(
                            UPDATE_PASSWORD_SQL
                    )
        ) {
            statement.setString(1, passwordHash);
            statement.setLong(2, userId);

            return statement.executeUpdate() == 1;
        }
    }
}