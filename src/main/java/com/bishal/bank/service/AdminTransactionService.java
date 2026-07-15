package com.bishal.bank.service;

import java.sql.SQLException;
import java.util.List;

import com.bishal.bank.dao.AdminTransactionDao;
import com.bishal.bank.model.AdminTransactionRecord;

public final class AdminTransactionService {

    private final AdminTransactionDao transactionDao;

    public AdminTransactionService() {
        transactionDao =
                new AdminTransactionDao();
    }

    public List<AdminTransactionRecord>
    getAllTransactions() throws SQLException {

        return transactionDao.findAllTransactions();
    }
}