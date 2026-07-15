package com.bishal.bank.service;

import java.sql.SQLException;

import com.bishal.bank.dao.AccountDao;
import com.bishal.bank.model.Account;

public final class AccountService {

    private final AccountDao accountDao;

    public AccountService() {
        accountDao = new AccountDao();
    }

    public Account getAccountByUserId(
            long userId
    ) throws SQLException {

        if (userId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid customer ID."
            );
        }

        return accountDao.findByUserId(userId);
    }
}