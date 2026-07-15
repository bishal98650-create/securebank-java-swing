package com.bishal.bank.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import com.bishal.bank.config.DatabaseConnection;
import com.bishal.bank.model.User;

public final class UserDao {

    private static final String FIND_BY_EMAIL_SQL = """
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
            WHERE email = ?
            """;

    private static final String EMAIL_EXISTS_SQL = """
            SELECT 1
            FROM users
            WHERE email = ?
            """;

    private static final String PHONE_EXISTS_SQL = """
            SELECT 1
            FROM users
            WHERE phone = ?
            """;

    private static final String INSERT_CUSTOMER_SQL = """
            INSERT INTO users (
                full_name,
                email,
                phone,
                password_hash,
                requested_account_type,
                role,
                status
            )
            VALUES (?, ?, ?, ?, ?, 'CUSTOMER', 'PENDING')
            """;

    private static final String INSERT_ADMIN_SQL = """
            INSERT INTO users (
                full_name,
                email,
                phone,
                password_hash,
                requested_account_type,
                role,
                status
            )
            VALUES (?, ?, ?, ?, 'SAVINGS', 'ADMIN', 'ACTIVE')
            """;

    private static final String LOGIN_LOG_SQL = """
            INSERT INTO login_logs (
                user_id,
                attempted_email,
                login_status,
                failure_reason
            )
            VALUES (?, ?, ?, ?)
            """;

    public User findByEmail(
            String email
    ) throws SQLException {

        try (
            Connection connection =
                    DatabaseConnection.getConnection();

            PreparedStatement statement =
                    connection.prepareStatement(
                            FIND_BY_EMAIL_SQL
                    )
        ) {
            statement.setString(1, email);

            try (
                ResultSet resultSet =
                        statement.executeQuery()
            ) {
                if (!resultSet.next()) {
                    return null;
                }

                return mapUser(resultSet);
            }
        }
    }

    public boolean emailExists(
            String email
    ) throws SQLException {

        return valueExists(
                EMAIL_EXISTS_SQL,
                email
        );
    }

    public boolean phoneExists(
            String phone
    ) throws SQLException {

        return valueExists(
                PHONE_EXISTS_SQL,
                phone
        );
    }

    private boolean valueExists(
            String sql,
            String value
    ) throws SQLException {

        try (
            Connection connection =
                    DatabaseConnection.getConnection();

            PreparedStatement statement =
                    connection.prepareStatement(sql)
        ) {
            statement.setString(1, value);

            try (
                ResultSet resultSet =
                        statement.executeQuery()
            ) {
                return resultSet.next();
            }
        }
    }

    public void insertCustomer(
            String fullName,
            String email,
            String phone,
            String passwordHash,
            String accountType
    ) throws SQLException {

        try (
            Connection connection =
                    DatabaseConnection.getConnection();

            PreparedStatement statement =
                    connection.prepareStatement(
                            INSERT_CUSTOMER_SQL
                    )
        ) {
            statement.setString(1, fullName);
            statement.setString(2, email);
            statement.setString(3, phone);
            statement.setString(4, passwordHash);
            statement.setString(5, accountType);

            statement.executeUpdate();
        }
    }

    public void insertAdminIfMissing(
            String fullName,
            String email,
            String phone,
            String passwordHash
    ) throws SQLException {

        if (emailExists(email)) {
            return;
        }

        try (
            Connection connection =
                    DatabaseConnection.getConnection();

            PreparedStatement statement =
                    connection.prepareStatement(
                            INSERT_ADMIN_SQL
                    )
        ) {
            statement.setString(1, fullName);
            statement.setString(2, email);
            statement.setString(3, phone);
            statement.setString(4, passwordHash);

            statement.executeUpdate();
        }
    }

    public void insertLoginLog(
            Long userId,
            String email,
            boolean successful,
            String reason
    ) {

        try (
            Connection connection =
                    DatabaseConnection.getConnection();

            PreparedStatement statement =
                    connection.prepareStatement(
                            LOGIN_LOG_SQL
                    )
        ) {
            if (userId == null) {
                statement.setNull(
                        1,
                        java.sql.Types.BIGINT
                );
            } else {
                statement.setLong(1, userId);
            }

            statement.setString(2, email);

            statement.setString(
                    3,
                    successful
                            ? "SUCCESS"
                            : "FAILED"
            );

            statement.setString(4, reason);

            statement.executeUpdate();

        } catch (SQLException exception) {
            System.err.println(
                    "Login log could not be saved: "
                            + exception.getMessage()
            );
        }
    }

    private User mapUser(
            ResultSet resultSet
    ) throws SQLException {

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