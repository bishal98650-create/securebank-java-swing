package com.bishal.bank.service;

import java.sql.SQLException;
import java.util.List;

import com.bishal.bank.dao.TransactionHistoryDao;
import com.bishal.bank.model.TransactionRecord;

public final class TransactionHistoryService {

    private final TransactionHistoryDao historyDao;

    public TransactionHistoryService() {
        historyDao = new TransactionHistoryDao();
    }

    public List<TransactionRecord> getHistory(
            long userId
    ) throws SQLException {

        if (userId <= 0) {
            throw new IllegalArgumentException(
                    "Invalid customer ID."
            );
        }

        return historyDao.findByUserId(userId);
    }
}