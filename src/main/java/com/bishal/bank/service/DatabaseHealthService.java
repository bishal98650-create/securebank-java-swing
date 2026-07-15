package com.bishal.bank.service;

import java.sql.SQLException;

import com.bishal.bank.dao.DatabaseHealthDao;
import com.bishal.bank.model.DatabaseStatus;

public final class DatabaseHealthService {

    private final DatabaseHealthDao databaseHealthDao;

    public DatabaseHealthService() {

        this.databaseHealthDao =
                new DatabaseHealthDao();
    }

    public DatabaseStatus testDatabaseConnection() {

        try {

            return databaseHealthDao
                    .checkConnection();

        } catch (SQLException exception) {

            return new DatabaseStatus(
                    false,
                    "Database connection failed: "
                            + exception.getMessage(),
                    "-",
                    "-",
                    "-"
            );

        } catch (
                ExceptionInInitializerError
                | IllegalStateException exception
        ) {

            return new DatabaseStatus(
                    false,
                    "Database configuration failed: "
                            + exception.getMessage(),
                    "-",
                    "-",
                    "-"
            );
        }
    }
}