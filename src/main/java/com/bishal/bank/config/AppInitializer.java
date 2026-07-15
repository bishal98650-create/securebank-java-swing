package com.bishal.bank.config;

import java.sql.SQLException;

import com.bishal.bank.dao.UserDao;
import com.bishal.bank.model.OperationResult;
import com.bishal.bank.util.PasswordUtil;

public final class AppInitializer {

    private static final String ADMIN_EMAIL =
            "admin@securebank.com";

    private static final String ADMIN_PASSWORD =
            "Admin@123";

    private AppInitializer() {
    }

    public static OperationResult initialize() {

        try {
            UserDao userDao = new UserDao();

            userDao.insertAdminIfMissing(
                    "SecureBank Administrator",
                    ADMIN_EMAIL,
                    "9999999999",
                    PasswordUtil.hashPassword(
                            ADMIN_PASSWORD
                    )
            );

            return OperationResult.success(
                    "Application initialized."
            );

        } catch (SQLException exception) {
            return OperationResult.failure(
                    "Application initialization failed: "
                            + exception.getMessage()
            );
        }
    }
}