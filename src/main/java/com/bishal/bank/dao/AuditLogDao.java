package com.bishal.bank.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

import com.bishal.bank.config.DatabaseConnection;
import com.bishal.bank.model.AuditLogRecord;

public final class AuditLogDao {

    private static final String INSERT_LOG_SQL = """
            INSERT INTO audit_logs (
                actor_user_id,
                action,
                details
            )
            VALUES (?, ?, ?)
            """;

    private static final String FIND_ALL_LOGS_SQL = """
            SELECT
                al.audit_id,
                al.action,
                al.details,
                al.created_at,
                u.full_name AS actor_name,
                u.email AS actor_email
            FROM audit_logs al
            LEFT JOIN users u
                ON u.user_id = al.actor_user_id
            ORDER BY
                al.created_at DESC,
                al.audit_id DESC
            """;

    public void insertLog(
            long actorUserId,
            String action,
            String details
    ) throws SQLException {

        try (
            Connection connection =
                    DatabaseConnection.getConnection();

            PreparedStatement statement =
                    connection.prepareStatement(
                            INSERT_LOG_SQL
                    )
        ) {
            statement.setLong(1, actorUserId);
            statement.setString(2, action);
            statement.setString(3, details);

            statement.executeUpdate();
        }
    }

    public List<AuditLogRecord> findAllLogs()
            throws SQLException {

        List<AuditLogRecord> logs =
                new ArrayList<>();

        try (
            Connection connection =
                    DatabaseConnection.getConnection();

            PreparedStatement statement =
                    connection.prepareStatement(
                            FIND_ALL_LOGS_SQL
                    );

            ResultSet resultSet =
                    statement.executeQuery()
        ) {
            while (resultSet.next()) {

                Timestamp timestamp =
                        resultSet.getTimestamp(
                                "created_at"
                        );

                logs.add(
                        new AuditLogRecord(
                                resultSet.getLong(
                                        "audit_id"
                                ),
                                resultSet.getString(
                                        "actor_name"
                                ),
                                resultSet.getString(
                                        "actor_email"
                                ),
                                resultSet.getString(
                                        "action"
                                ),
                                resultSet.getString(
                                        "details"
                                ),
                                timestamp == null
                                        ? null
                                        : timestamp
                                                .toLocalDateTime()
                        )
                );
            }
        }

        return logs;
    }
}