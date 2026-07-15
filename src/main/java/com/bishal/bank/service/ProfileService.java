package com.bishal.bank.service;

import java.sql.SQLException;

import com.bishal.bank.dao.ProfileDao;
import com.bishal.bank.model.OperationResult;
import com.bishal.bank.model.User;
import com.bishal.bank.util.PasswordUtil;
import com.bishal.bank.util.ValidationUtil;

public final class ProfileService {

    private final ProfileDao profileDao;

    public ProfileService() {
        profileDao = new ProfileDao();
    }

    public User getProfile(
            long userId
    ) throws SQLException {

        if (userId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid customer ID."
            );
        }

        return profileDao.findByUserId(userId);
    }

    public OperationResult updateProfile(
            long userId,
            String fullName,
            String phone
    ) {
        String cleanName =
                fullName == null
                        ? ""
                        : fullName.trim();

        String cleanPhone =
                phone == null
                        ? ""
                        : phone.trim();

        if (!ValidationUtil.isValidName(cleanName)) {
            return OperationResult.failure(
                    "Enter a valid full name."
            );
        }

        if (!ValidationUtil.isValidPhone(cleanPhone)) {
            return OperationResult.failure(
                    "Phone number must contain exactly 10 digits."
            );
        }

        try {
            if (
                profileDao.phoneExistsForAnotherUser(
                        cleanPhone,
                        userId
                )
            ) {
                return OperationResult.failure(
                        "This phone number is already registered."
                );
            }

            boolean updated =
                    profileDao.updateProfile(
                            userId,
                            cleanName,
                            cleanPhone
                    );

            if (!updated) {
                return OperationResult.failure(
                        "Customer profile could not be updated."
                );
            }

            return OperationResult.success(
                    "Profile updated successfully."
            );

        } catch (SQLException exception) {
            return OperationResult.failure(
                    "Profile update failed: "
                            + exception.getMessage()
            );
        }
    }

    public OperationResult changePassword(
            long userId,
            String currentPassword,
            String newPassword,
            String confirmPassword
    ) {
        if (
            currentPassword == null
            || currentPassword.isBlank()
        ) {
            return OperationResult.failure(
                    "Enter your current password."
            );
        }

        if (!ValidationUtil.isStrongPassword(newPassword)) {
            return OperationResult.failure(
                    "New password must contain at least 8 characters, "
                            + "including uppercase, lowercase, "
                            + "number and special character."
            );
        }

        if (!newPassword.equals(confirmPassword)) {
            return OperationResult.failure(
                    "New password and confirm password do not match."
            );
        }

        try {
            User user =
                    profileDao.findByUserId(userId);

            if (user == null) {
                return OperationResult.failure(
                        "Customer profile was not found."
                );
            }

            if (
                !PasswordUtil.verifyPassword(
                        currentPassword,
                        user.getPasswordHash()
                )
            ) {
                return OperationResult.failure(
                        "Current password is incorrect."
                );
            }

            if (
                PasswordUtil.verifyPassword(
                        newPassword,
                        user.getPasswordHash()
                )
            ) {
                return OperationResult.failure(
                        "New password must be different "
                                + "from the current password."
                );
            }

            String newPasswordHash =
                    PasswordUtil.hashPassword(
                            newPassword
                    );

            boolean updated =
                    profileDao.updatePassword(
                            userId,
                            newPasswordHash
                    );

            if (!updated) {
                return OperationResult.failure(
                        "Password could not be updated."
                );
            }

            return OperationResult.success(
                    "Password changed successfully.\n"
                            + "Use your new password during the next login."
            );

        } catch (SQLException exception) {
            return OperationResult.failure(
                    "Password change failed: "
                            + exception.getMessage()
            );
        }
    }
}