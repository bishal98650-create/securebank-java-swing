package com.bishal.bank.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import com.bishal.bank.config.DatabaseConnection;
import com.bishal.bank.model.DatabaseStatus;

public final class DatabaseHealthDao {

    private static final String DATABASE_TEST_SQL =

            "SELECT "
            + "DATABASE() AS database_name, "
            + "VERSION() AS server_version, "
            + "NOW() AS server_time";

    public DatabaseStatus checkConnection()
            throws SQLException {

        try (
            Connection connection =
                    DatabaseConnection.getConnection();

            PreparedStatement statement =
                    connection.prepareStatement(
                            DATABASE_TEST_SQL
                    );

            ResultSet resultSet =
                    statement.executeQuery()
        ) {

            if (!resultSet.next()) {

                return new DatabaseStatus(
                        false,
                        "Connection opened, but MySQL returned no result.",
                        "-",
                        "-",
                        "-"
                );
            }

            return new DatabaseStatus(
                    true,
                    "Java successfully connected to MySQL.",
                    resultSet.getString("database_name"),
                    resultSet.getString("server_version"),
                    resultSet.getString("server_time")
            );
        }
    }
}