package com.bishal.bank.ui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.Locale;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingWorker;

import com.bishal.bank.model.Account;
import com.bishal.bank.model.OperationResult;
import com.bishal.bank.model.User;
import com.bishal.bank.service.AccountService;
import com.bishal.bank.service.BankingTransactionService;

public final class CustomerDashboard extends JFrame {

    private static final long serialVersionUID = 1L;

    private final User customer;
    private final AccountService accountService;

    private final BankingTransactionService
            transactionService;

    private final JLabel accountNumberValue;
    private final JLabel accountTypeValue;
    private final JLabel balanceValue;
    private final JLabel accountStatusValue;
    private final JLabel informationLabel;

    private final JButton refreshButton;
    private final JButton depositButton;
    private final JButton withdrawButton;

    public CustomerDashboard(User user) {

        customer = user;

        accountService = new AccountService();

        transactionService =
                new BankingTransactionService();

        accountNumberValue = new JLabel("-");
        accountTypeValue = new JLabel("-");
        balanceValue = new JLabel("₹0.00");
        accountStatusValue = new JLabel("-");

        informationLabel =
                new JLabel(
                        "Loading account information...",
                        SwingConstants.CENTER
                );

        refreshButton =
                new JButton("Refresh Account");

        depositButton =
                new JButton("Deposit Money");

        withdrawButton =
                new JButton("Withdraw Money");

        configureFrame();
        buildInterface();
        registerEvents();

        loadAccountInformation();
    }

    private void configureFrame() {

        setTitle(
                "SecureBank - Customer Dashboard"
        );

        setDefaultCloseOperation(
                JFrame.EXIT_ON_CLOSE
        );

        setSize(1000, 620);

        setMinimumSize(
                new Dimension(850, 520)
        );

        setLocationRelativeTo(null);
    }

    private void buildInterface() {

        JPanel mainPanel =
                new JPanel(
                        new BorderLayout(20, 20)
                );

        mainPanel.setBorder(
                BorderFactory.createEmptyBorder(
                        25,
                        35,
                        25,
                        35
                )
        );

        JLabel titleLabel =
                new JLabel(
                        "SecureBank Customer Dashboard",
                        SwingConstants.CENTER
                );

        titleLabel.setFont(
                new Font(
                        Font.SANS_SERIF,
                        Font.BOLD,
                        28
                )
        );

        JLabel welcomeLabel =
                new JLabel(
                        "Welcome, "
                                + customer.getFullName(),
                        SwingConstants.CENTER
                );

        welcomeLabel.setFont(
                new Font(
                        Font.SANS_SERIF,
                        Font.PLAIN,
                        17
                )
        );

        JPanel headingPanel =
                new JPanel(
                        new GridLayout(2, 1, 0, 8)
                );

        headingPanel.add(titleLabel);
        headingPanel.add(welcomeLabel);

        JPanel accountPanel =
                new JPanel(
                        new GridLayout(
                                4,
                                2,
                                25,
                                25
                        )
                );

        accountPanel.setBorder(
                BorderFactory.createCompoundBorder(
                        BorderFactory.createTitledBorder(
                                "Bank Account Information"
                        ),
                        BorderFactory.createEmptyBorder(
                                35,
                                55,
                                35,
                                55
                        )
                )
        );

        accountNumberValue.setFont(
                new Font(
                        Font.MONOSPACED,
                        Font.BOLD,
                        17
                )
        );

        balanceValue.setFont(
                new Font(
                        Font.SANS_SERIF,
                        Font.BOLD,
                        24
                )
        );

        accountPanel.add(
                new JLabel("Account Number:")
        );

        accountPanel.add(accountNumberValue);

        accountPanel.add(
                new JLabel("Account Type:")
        );

        accountPanel.add(accountTypeValue);

        accountPanel.add(
                new JLabel("Available Balance:")
        );

        accountPanel.add(balanceValue);

        accountPanel.add(
                new JLabel("Account Status:")
        );

        accountPanel.add(accountStatusValue);

        JButton transferButton =
                new JButton("Transfer Money");

        JButton historyButton =
                new JButton("Transaction History");
        
        JButton profileButton =
        new JButton("My Profile");

        profileButton.addActionListener(
        event -> {
            ProfileFrame profileFrame =
                    new ProfileFrame(customer);

            profileFrame.setVisible(true);
        }
        );        
        
        JButton logoutButton =
                new JButton("Logout");

        transferButton.addActionListener(
        event -> {
            TransferFrame transferFrame =
                    new TransferFrame(
                            customer,
                            this::loadAccountInformation
                    );

            transferFrame.setVisible(true);
        }
        );

        historyButton.addActionListener(
        event -> {
            TransactionHistoryFrame historyFrame =
                    new TransactionHistoryFrame(
                            customer
                    );

            historyFrame.setVisible(true);
        }
        );

        logoutButton.addActionListener(event -> {
            dispose();
            new LoginFrame().setVisible(true);
        });

        JPanel actionPanel =
                new JPanel(
                        new FlowLayout(
                                FlowLayout.CENTER,
                                10,
                                5
                        )
                );

        actionPanel.add(refreshButton);
        actionPanel.add(depositButton);
        actionPanel.add(withdrawButton);
        actionPanel.add(transferButton);
        actionPanel.add(historyButton);
        actionPanel.add(profileButton);
        actionPanel.add(logoutButton);

        JPanel bottomPanel =
                new JPanel(
                        new BorderLayout(5, 12)
                );

        bottomPanel.add(
                informationLabel,
                BorderLayout.NORTH
        );

        bottomPanel.add(
                actionPanel,
                BorderLayout.SOUTH
        );

        mainPanel.add(
                headingPanel,
                BorderLayout.NORTH
        );

        mainPanel.add(
                accountPanel,
                BorderLayout.CENTER
        );

        mainPanel.add(
                bottomPanel,
                BorderLayout.SOUTH
        );

        setContentPane(mainPanel);
    }

    private void registerEvents() {

        refreshButton.addActionListener(
                event -> loadAccountInformation()
        );

        depositButton.addActionListener(
                event -> requestDeposit()
        );

        withdrawButton.addActionListener(
                event -> requestWithdrawal()
        );
    }

    private void requestDeposit() {

        String amount =
                JOptionPane.showInputDialog(
                        this,
                        "Enter the amount to deposit:",
                        "Deposit Money",
                        JOptionPane.QUESTION_MESSAGE
                );

        if (amount == null) {
            return;
        }

        processMoneyOperation(
                amount,
                true
        );
    }

    private void requestWithdrawal() {

        String amount =
                JOptionPane.showInputDialog(
                        this,
                        "Enter the amount to withdraw:",
                        "Withdraw Money",
                        JOptionPane.QUESTION_MESSAGE
                );

        if (amount == null) {
            return;
        }

        processMoneyOperation(
                amount,
                false
        );
    }

    private void processMoneyOperation(
            String amount,
            boolean deposit
    ) {
        setTransactionButtonsEnabled(false);

        informationLabel.setText(
                deposit
                        ? "Processing deposit..."
                        : "Processing withdrawal..."
        );

        SwingWorker<OperationResult, Void> worker =
                new SwingWorker<>() {

                    @Override
                    protected OperationResult
                    doInBackground() {

                        if (deposit) {
                            return transactionService.deposit(
                                    customer.getUserId(),
                                    amount
                            );
                        }

                        return transactionService.withdraw(
                                customer.getUserId(),
                                amount
                        );
                    }

                    @Override
                    protected void done() {

                        try {
                            OperationResult result = get();

                            JOptionPane.showMessageDialog(
                                    CustomerDashboard.this,
                                    result.getMessage(),
                                    result.isSuccessful()
                                            ? "Transaction Successful"
                                            : "Transaction Failed",
                                    result.isSuccessful()
                                            ? JOptionPane.INFORMATION_MESSAGE
                                            : JOptionPane.ERROR_MESSAGE
                            );

                            if (result.isSuccessful()) {
                                loadAccountInformation();
                            } else {
                                informationLabel.setText(
                                        "Transaction was not completed."
                                );
                            }

                        } catch (Exception exception) {

                            JOptionPane.showMessageDialog(
                                    CustomerDashboard.this,
                                    exception.getMessage(),
                                    "Unexpected Error",
                                    JOptionPane.ERROR_MESSAGE
                            );

                            informationLabel.setText(
                                    "Unexpected transaction error."
                            );

                        } finally {
                            setTransactionButtonsEnabled(true);
                        }
                    }
                };

        worker.execute();
    }

    private void loadAccountInformation() {

        setTransactionButtonsEnabled(false);

        informationLabel.setText(
                "Loading account information..."
        );

        SwingWorker<Account, Void> worker =
                new SwingWorker<>() {

                    @Override
                    protected Account doInBackground()
                            throws Exception {

                        return accountService
                                .getAccountByUserId(
                                        customer.getUserId()
                                );
                    }

                    @Override
                    protected void done() {

                        try {
                            Account account = get();

                            if (account == null) {

                                clearAccountInformation();

                                informationLabel.setText(
                                        "No bank account was found."
                                );

                                return;
                            }

                            displayAccountInformation(
                                    account
                            );

                            informationLabel.setText(
                                    "Account information loaded successfully."
                            );

                        } catch (Exception exception) {

                            clearAccountInformation();

                            informationLabel.setText(
                                    "Unable to load account information."
                            );

                            JOptionPane.showMessageDialog(
                                    CustomerDashboard.this,
                                    exception.getMessage(),
                                    "Loading Failed",
                                    JOptionPane.ERROR_MESSAGE
                            );

                        } finally {
                            setTransactionButtonsEnabled(true);
                        }
                    }
                };

        worker.execute();
    }

    private void displayAccountInformation(
            Account account
    ) {
        accountNumberValue.setText(
                account.getAccountNumber()
        );

        accountTypeValue.setText(
                account.getAccountType()
        );

        balanceValue.setText(
                formatCurrency(account.getBalance())
        );

        accountStatusValue.setText(
                account.getAccountStatus()
        );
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

    private void clearAccountInformation() {

        accountNumberValue.setText("-");
        accountTypeValue.setText("-");
        balanceValue.setText("₹0.00");
        accountStatusValue.setText("-");
    }

    private void setTransactionButtonsEnabled(
            boolean enabled
    ) {
        refreshButton.setEnabled(enabled);
        depositButton.setEnabled(enabled);
        withdrawButton.setEnabled(enabled);
    }

    private void showFutureFeatureMessage(
            String featureName
    ) {
        JOptionPane.showMessageDialog(
                this,
                featureName
                        + " will be connected in the next module.",
                featureName,
                JOptionPane.INFORMATION_MESSAGE
        );
    }
}