package com.bishal.bank.service;

import java.sql.SQLException;

import com.bishal.bank.dao.UserDao;
import com.bishal.bank.model.AuthenticationResult;
import com.bishal.bank.model.User;
import com.bishal.bank.util.PasswordUtil;
import com.bishal.bank.util.ValidationUtil;

public final class AuthenticationService {

    private final UserDao userDao;

    public AuthenticationService() {
        this.userDao = new UserDao();
    }

    public AuthenticationResult login(
            String email,
            String password
    ) {
        String cleanEmail =
                ValidationUtil.normalizeEmail(email);

        if (cleanEmail.isBlank()) {
            return AuthenticationResult.failure(
                    "Enter your email address."
            );
        }

        if (password == null || password.isBlank()) {
            return AuthenticationResult.failure(
                    "Enter your password."
            );
        }

        try {
            User user =
                    userDao.findByEmail(cleanEmail);

            if (user == null) {
                userDao.insertLoginLog(
                        null,
                        cleanEmail,
                        false,
                        "Email not registered"
                );

                return AuthenticationResult.failure(
                        "Invalid email or password."
                );
            }

            if (
                !PasswordUtil.verifyPassword(
                        password,
                        user.getPasswordHash()
                )
            ) {
                userDao.insertLoginLog(
                        user.getUserId(),
                        cleanEmail,
                        false,
                        "Incorrect password"
                );

                return AuthenticationResult.failure(
                        "Invalid email or password."
                );
            }

            if ("PENDING".equals(user.getStatus())) {
                return AuthenticationResult.failure(
                        "Your registration is waiting for admin approval."
                );
            }

            if ("REJECTED".equals(user.getStatus())) {
                return AuthenticationResult.failure(
                        "Your registration was rejected."
                );
            }

            if ("BLOCKED".equals(user.getStatus())) {
                return AuthenticationResult.failure(
                        "Your banking access is blocked."
                );
            }

            userDao.insertLoginLog(
                    user.getUserId(),
                    cleanEmail,
                    true,
                    null
            );

            return AuthenticationResult.success(
                    "Login successful.",
                    user
            );

        } catch (SQLException exception) {
            return AuthenticationResult.failure(
                    "Login failed: "
                            + exception.getMessage()
            );
        }
    }
}