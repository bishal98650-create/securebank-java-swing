package com.bishal.bank.ui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.SwingWorker;

import com.bishal.bank.model.OperationResult;
import com.bishal.bank.model.User;
import com.bishal.bank.service.TransferService;

public final class TransferFrame extends JFrame {

    private static final long serialVersionUID = 1L;

    private final User customer;
    private final Runnable successCallback;

    private final JTextField accountNumberField;
    private final JTextField amountField;

    private final JButton transferButton;

    private final TransferService transferService;

    public TransferFrame(
            User customer,
            Runnable successCallback
    ) {
        this.customer = customer;
        this.successCallback = successCallback;

        transferService = new TransferService();

        accountNumberField = new JTextField();
        amountField = new JTextField();

        transferButton =
                new JButton("Transfer Money");

        configureFrame();
        buildInterface();
        registerEvents();
    }

    private void configureFrame() {

        setTitle("SecureBank - Transfer Money");

        setDefaultCloseOperation(
                JFrame.DISPOSE_ON_CLOSE
        );

        setSize(550, 350);

        setMinimumSize(
                new Dimension(500, 320)
        );

        setLocationRelativeTo(null);
    }

    private void buildInterface() {

        JLabel headingLabel =
                new JLabel(
                        "Transfer Money",
                        JLabel.CENTER
                );

        JPanel formPanel =
                new JPanel(
                        new GridLayout(
                                2,
                                2,
                                15,
                                20
                        )
                );

        formPanel.setBorder(
                BorderFactory.createEmptyBorder(
                        45,
                        50,
                        35,
                        50
                )
        );

        formPanel.add(
                new JLabel(
                        "Receiver Account Number:"
                )
        );

        formPanel.add(accountNumberField);

        formPanel.add(
                new JLabel("Amount:")
        );

        formPanel.add(amountField);

        JButton cancelButton =
                new JButton("Cancel");

        cancelButton.addActionListener(
                event -> dispose()
        );

        JPanel buttonPanel = new JPanel();

        buttonPanel.add(transferButton);
        buttonPanel.add(cancelButton);

        add(headingLabel, BorderLayout.NORTH);
        add(formPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private void registerEvents() {

        transferButton.addActionListener(
                event -> performTransfer()
        );

        amountField.addActionListener(
                event -> performTransfer()
        );
    }

    private void performTransfer() {

        int confirmation =
                JOptionPane.showConfirmDialog(
                        this,
                        "Transfer money to account:\n"
                                + accountNumberField
                                        .getText()
                                        .trim()
                                + "?",
                        "Confirm Transfer",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.QUESTION_MESSAGE
                );

        if (confirmation != JOptionPane.YES_OPTION) {
            return;
        }

        transferButton.setEnabled(false);

        SwingWorker<OperationResult, Void> worker =
                new SwingWorker<>() {

                    @Override
                    protected OperationResult
                    doInBackground() {

                        return transferService.transfer(
                                customer.getUserId(),
                                accountNumberField.getText(),
                                amountField.getText()
                        );
                    }

                    @Override
                    protected void done() {

                        try {
                            OperationResult result = get();

                            JOptionPane.showMessageDialog(
                                    TransferFrame.this,
                                    result.getMessage(),
                                    result.isSuccessful()
                                            ? "Transfer Successful"
                                            : "Transfer Failed",
                                    result.isSuccessful()
                                            ? JOptionPane.INFORMATION_MESSAGE
                                            : JOptionPane.ERROR_MESSAGE
                            );

                            if (result.isSuccessful()) {

                                if (successCallback != null) {
                                    successCallback.run();
                                }

                                dispose();
                            }

                        } catch (Exception exception) {

                            JOptionPane.showMessageDialog(
                                    TransferFrame.this,
                                    exception.getMessage(),
                                    "Unexpected Error",
                                    JOptionPane.ERROR_MESSAGE
                            );

                        } finally {
                            transferButton.setEnabled(true);
                        }
                    }
                };

        worker.execute();
    }
}