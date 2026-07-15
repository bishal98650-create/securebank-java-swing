package com.bishal.bank.service;

import java.sql.SQLException;

import com.bishal.bank.dao.UserDao;
import com.bishal.bank.model.OperationResult;
import com.bishal.bank.util.PasswordUtil;
import com.bishal.bank.util.ValidationUtil;

public final class RegistrationService {

    private final UserDao userDao;

    public RegistrationService() {
        this.userDao = new UserDao();
    }

    public OperationResult registerCustomer(
            String fullName,
            String email,
            String phone,
            String password,
            String confirmPassword,
            String accountType
    ) {
        String cleanName =
                fullName == null
                        ? ""
                        : fullName.trim();

        String cleanEmail =
                ValidationUtil.normalizeEmail(email);

        String cleanPhone =
                phone == null
                        ? ""
                        : phone.trim();

        if (!ValidationUtil.isValidName(cleanName)) {
            return OperationResult.failure(
                    "Enter a valid full name."
            );
        }

        if (!ValidationUtil.isValidEmail(cleanEmail)) {
            return OperationResult.failure(
                    "Enter a valid email address."
            );
        }

        if (!ValidationUtil.isValidPhone(cleanPhone)) {
            return OperationResult.failure(
                    "Phone number must contain exactly 10 digits."
            );
        }

        if (!ValidationUtil.isStrongPassword(password)) {
            return OperationResult.failure(
                    "Password must contain at least 8 characters, "
                            + "including uppercase, lowercase, "
                            + "number and special character."
            );
        }

        if (!password.equals(confirmPassword)) {
            return OperationResult.failure(
                    "Password and confirm password do not match."
            );
        }

        if (
            !"SAVINGS".equals(accountType)
            && !"CURRENT".equals(accountType)
        ) {
            return OperationResult.failure(
                    "Select a valid account type."
            );
        }

        try {
            if (userDao.emailExists(cleanEmail)) {
                return OperationResult.failure(
                        "An account already exists with this email."
                );
            }

            if (userDao.phoneExists(cleanPhone)) {
                return OperationResult.failure(
                        "An account already exists with this phone number."
                );
            }

            String passwordHash =
                    PasswordUtil.hashPassword(password);

            userDao.insertCustomer(
                    cleanName,
                    cleanEmail,
                    cleanPhone,
                    passwordHash,
                    accountType
            );

            return OperationResult.success(
                    "Registration submitted successfully.\n"
                            + "Admin approval is required before login."
            );

        } catch (SQLException exception) {
            return OperationResult.failure(
                    "Registration failed: "
                            + exception.getMessage()
            );
        }
    }
}