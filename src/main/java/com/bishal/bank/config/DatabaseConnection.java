package com.bishal.bank.config;

import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.Properties;

public final class DatabaseConnection {

    private static final Properties DATABASE_PROPERTIES =
            new Properties();

    static {
        loadDatabaseProperties();
        loadJdbcDriver();
    }

    private DatabaseConnection() {
        // Utility class, so object creation is not allowed.
    }

    private static void loadDatabaseProperties() {

        try (
            InputStream inputStream =
                    DatabaseConnection.class
                            .getClassLoader()
                            .getResourceAsStream("db.properties")
        ) {

            if (inputStream == null) {
                throw new IllegalStateException(
                        "db.properties was not found in src/main/resources."
                );
            }

            DATABASE_PROPERTIES.load(inputStream);

        } catch (IOException exception) {

            throw new ExceptionInInitializerError(
                    "Unable to read db.properties: "
                            + exception.getMessage()
            );
        }
    }

    private static void loadJdbcDriver() {

        String driver =
                DATABASE_PROPERTIES.getProperty("db.driver");

        try {
            Class.forName(driver);

        } catch (ClassNotFoundException exception) {

            throw new ExceptionInInitializerError(
                    "MySQL JDBC driver was not found."
            );
        }
    }

    public static Connection getConnection()
            throws SQLException {

        String url =
                DATABASE_PROPERTIES.getProperty("db.url");

        String username =
                DATABASE_PROPERTIES.getProperty("db.username");

        String password =
                DATABASE_PROPERTIES.getProperty("db.password");

        return DriverManager.getConnection(
                url,
                username,
                password
        );
    }
}