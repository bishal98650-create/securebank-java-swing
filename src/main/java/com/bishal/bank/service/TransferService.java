package com.bishal.bank.service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.sql.SQLException;
import java.text.NumberFormat;
import java.util.Locale;

import com.bishal.bank.dao.TransferDao;
import com.bishal.bank.model.OperationResult;

public final class TransferService {

    private static final BigDecimal MAX_TRANSFER =
            new BigDecimal("1000000.00");

    private final TransferDao transferDao;

    public TransferService() {
        transferDao = new TransferDao();
    }

    public OperationResult transfer(
            long senderUserId,
            String receiverAccountNumber,
            String amountText
    ) {
        try {
            String cleanAccountNumber =
                    validateAccountNumber(
                            receiverAccountNumber
                    );

            BigDecimal amount =
                    validateAmount(amountText);

            String referenceNumber =
                    transferDao.transfer(
                            senderUserId,
                            cleanAccountNumber,
                            amount
                    );

            return OperationResult.success(
                    "Money transferred successfully.\n\n"
                            + "Amount: "
                            + formatCurrency(amount)
                            + "\nReceiver Account: "
                            + cleanAccountNumber
                            + "\nReference Number: "
                            + referenceNumber
            );

        } catch (IllegalArgumentException exception) {
            return OperationResult.failure(
                    exception.getMessage()
            );

        } catch (SQLException exception) {
            return OperationResult.failure(
                    "Transfer failed: "
                            + exception.getMessage()
            );
        }
    }

    private String validateAccountNumber(
            String accountNumber
    ) {
        if (
            accountNumber == null
            || accountNumber.trim().isEmpty()
        ) {
            throw new IllegalArgumentException(
                    "Enter the receiver account number."
            );
        }

        String cleanAccountNumber =
                accountNumber.trim().toUpperCase();

        if (
            cleanAccountNumber.length() > 20
            || !cleanAccountNumber.matches(
                    "[A-Z0-9]+"
            )
        ) {
            throw new IllegalArgumentException(
                    "Enter a valid receiver account number."
            );
        }

        return cleanAccountNumber;
    }

    private BigDecimal validateAmount(
            String amountText
    ) {
        if (
            amountText == null
            || amountText.trim().isEmpty()
        ) {
            throw new IllegalArgumentException(
                    "Enter the transfer amount."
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

        if (amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Transfer amount must be greater than zero."
            );
        }

        if (amount.compareTo(MAX_TRANSFER) > 0) {
            throw new IllegalArgumentException(
                    "Maximum transfer amount is ₹10,00,000."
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