package com.bishal.bank.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.util.Locale;

import com.bishal.bank.dao.BankingTransactionDao;
import com.bishal.bank.model.OperationResult;

public final class BankingTransactionService {

    private static final BigDecimal MAX_AMOUNT =
            new BigDecimal("1000000.00");

    private final BankingTransactionDao transactionDao;

    public BankingTransactionService() {
        transactionDao = new BankingTransactionDao();
    }

    public OperationResult deposit(
            long userId,
            String amountText
    ) {
        try {
            BigDecimal amount =
                    validateAmount(amountText);

            BigDecimal newBalance =
                    transactionDao.deposit(
                            userId,
                            amount
                    );

            return OperationResult.success(
                    "Deposit completed successfully.\n\n"
                            + "Deposited Amount: "
                            + formatCurrency(amount)
                            + "\nAvailable Balance: "
                            + formatCurrency(newBalance)
            );

        } catch (IllegalArgumentException exception) {
            return OperationResult.failure(
                    exception.getMessage()
            );

        } catch (SQLException exception) {
            return OperationResult.failure(
                    "Deposit failed: "
                            + exception.getMessage()
            );
        }
    }

    public OperationResult withdraw(
            long userId,
            String amountText
    ) {
        try {
            BigDecimal amount =
                    validateAmount(amountText);

            BigDecimal newBalance =
                    transactionDao.withdraw(
                            userId,
                            amount
                    );

            return OperationResult.success(
                    "Withdrawal completed successfully.\n\n"
                            + "Withdrawn Amount: "
                            + formatCurrency(amount)
                            + "\nAvailable Balance: "
                            + formatCurrency(newBalance)
            );

        } catch (IllegalArgumentException exception) {
            return OperationResult.failure(
                    exception.getMessage()
            );

        } catch (SQLException exception) {
            return OperationResult.failure(
                    "Withdrawal failed: "
                            + exception.getMessage()
            );
        }
    }

    private BigDecimal validateAmount(
            String amountText
    ) {
        if (
            amountText == null
            || amountText.trim().isEmpty()
        ) {
            throw new IllegalArgumentException(
                    "Enter a transaction amount."
            );
        }

        String cleanAmount =
                amountText.trim()
                        .replace(",", "");

        BigDecimal amount;

        try {
            amount = new BigDecimal(cleanAmount);

        } catch (NumberFormatException exception) {
            throw new IllegalArgumentException(
                    "Enter a valid numerical amount."
            );
        }

        if (amount.scale() > 2) {
            throw new IllegalArgumentException(
                    "Amount can contain maximum two decimal places."
            );
        }

        amount = amount.setScale(
                2,
                RoundingMode.UNNECESSARY
        );

        if (
            amount.compareTo(BigDecimal.ZERO) <= 0
        ) {
            throw new IllegalArgumentException(
                    "Amount must be greater than zero."
            );
        }

        if (
            amount.compareTo(MAX_AMOUNT) > 0
        ) {
            throw new IllegalArgumentException(
                    "Maximum amount allowed per transaction is ₹10,00,000."
            );
        }

        return amount;
    }

    private String formatCurrency(
            BigDecimal amount
    ) {
        NumberFormat currencyFormat =
                NumberFormat.getCurrencyInstance(
                        new Locale("en", "IN")
                );

        return currencyFormat.format(amount);
    }
}