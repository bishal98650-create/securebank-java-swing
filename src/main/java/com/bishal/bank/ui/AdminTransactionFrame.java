package com.bishal.bank.ui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.math.BigDecimal;
import java.text.NumberFormat;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;

import com.bishal.bank.model.AdminTransactionRecord;
import com.bishal.bank.service.AdminTransactionService;

public final class AdminTransactionFrame extends JFrame {

    private static final long serialVersionUID = 1L;

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern(
                    "dd-MM-yyyy HH:mm:ss"
            );

    private final AdminTransactionService
            transactionService;

    private final DefaultTableModel tableModel;
    private final JTable transactionTable;

    private final JLabel statusLabel;
    private final JButton refreshButton;

    public AdminTransactionFrame() {

        transactionService =
                new AdminTransactionService();

        tableModel =
                new DefaultTableModel(
                        new Object[] {
                            "Date and Time",
                            "Reference Number",
                            "Type",
                            "Sender Name",
                            "Sender Account",
                            "Receiver Name",
                            "Receiver Account",
                            "Amount",
                            "Status",
                            "Description"
                        },
                        0
                ) {
                    private static final long serialVersionUID =
                            1L;

                    @Override
                    public boolean isCellEditable(
                            int row,
                            int column
                    ) {
                        return false;
                    }
                };

        transactionTable =
                new JTable(tableModel);

        statusLabel =
                new JLabel(
                        "Loading transactions...",
                        SwingConstants.CENTER
                );

        refreshButton =
                new JButton("Refresh");

        configureFrame();
        buildInterface();
        registerEvents();

        loadTransactions();
    }

    private void configureFrame() {

        setTitle(
                "SecureBank - All Transactions"
        );

        setDefaultCloseOperation(
                JFrame.DISPOSE_ON_CLOSE
        );

        setSize(1400, 700);

        setMinimumSize(
                new Dimension(1100, 550)
        );

        setLocationRelativeTo(null);
    }

    private void buildInterface() {

        JPanel mainPanel =
                new JPanel(
                        new BorderLayout(15, 15)
                );

        mainPanel.setBorder(
                BorderFactory.createEmptyBorder(
                        20,
                        25,
                        20,
                        25
                )
        );

        JLabel titleLabel =
                new JLabel(
                        "All Banking Transactions",
                        SwingConstants.CENTER
                );

        titleLabel.setFont(
                new Font(
                        Font.SANS_SERIF,
                        Font.BOLD,
                        28
                )
        );

        transactionTable.setRowHeight(28);
        transactionTable.setAutoCreateRowSorter(true);

        transactionTable.getTableHeader()
                .setReorderingAllowed(false);

        transactionTable.getColumnModel()
                .getColumn(0)
                .setPreferredWidth(145);

        transactionTable.getColumnModel()
                .getColumn(1)
                .setPreferredWidth(200);

        transactionTable.getColumnModel()
                .getColumn(9)
                .setPreferredWidth(260);

        JScrollPane scrollPane =
                new JScrollPane(transactionTable);

        JButton closeButton =
                new JButton("Close");

        closeButton.addActionListener(
                event -> dispose()
        );

        JPanel buttonPanel =
                new JPanel(
                        new FlowLayout(
                                FlowLayout.CENTER,
                                12,
                                5
                        )
                );

        buttonPanel.add(refreshButton);
        buttonPanel.add(closeButton);

        JPanel bottomPanel =
                new JPanel(
                        new BorderLayout(5, 10)
                );

        bottomPanel.add(
                statusLabel,
                BorderLayout.NORTH
        );

        bottomPanel.add(
                buttonPanel,
                BorderLayout.SOUTH
        );

        mainPanel.add(
                titleLabel,
                BorderLayout.NORTH
        );

        mainPanel.add(
                scrollPane,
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
                event -> loadTransactions()
        );
    }

    private void loadTransactions() {

        refreshButton.setEnabled(false);

        statusLabel.setText(
                "Loading transactions..."
        );

        SwingWorker<
                List<AdminTransactionRecord>,
                Void
        > worker = new SwingWorker<>() {

            @Override
            protected List<AdminTransactionRecord>
            doInBackground() throws Exception {

                return transactionService
                        .getAllTransactions();
            }

            @Override
            protected void done() {

                try {
                    List<AdminTransactionRecord>
                            transactions = get();

                    tableModel.setRowCount(0);

                    for (
                        AdminTransactionRecord transaction
                            : transactions
                    ) {
                        tableModel.addRow(
                                new Object[] {
                                    formatDateTime(
                                            transaction
                                                    .getCreatedAt()
                                    ),
                                    transaction
                                            .getReferenceNumber(),
                                    transaction
                                            .getTransactionType(),
                                    valueOrDash(
                                            transaction
                                                    .getSenderName()
                                    ),
                                    valueOrDash(
                                            transaction
                                                    .getSenderAccount()
                                    ),
                                    valueOrDash(
                                            transaction
                                                    .getReceiverName()
                                    ),
                                    valueOrDash(
                                            transaction
                                                    .getReceiverAccount()
                                    ),
                                    formatCurrency(
                                            transaction
                                                    .getAmount()
                                    ),
                                    transaction.getStatus(),
                                    transaction
                                            .getDescription()
                                }
                        );
                    }

                    statusLabel.setText(
                            transactions.size()
                                    + " transaction(s) found."
                    );

                } catch (Exception exception) {

                    statusLabel.setText(
                            "Unable to load transactions."
                    );

                    JOptionPane.showMessageDialog(
                            AdminTransactionFrame.this,
                            exception.getMessage(),
                            "Loading Failed",
                            JOptionPane.ERROR_MESSAGE
                    );

                } finally {
                    refreshButton.setEnabled(true);
                }
            }
        };

        worker.execute();
    }

    private String valueOrDash(
            String value
    ) {
        if (
            value == null
            || value.isBlank()
        ) {
            return "-";
        }

        return value;
    }

    private String formatCurrency(
            BigDecimal amount
    ) {
        if (amount == null) {
            return "-";
        }

        NumberFormat currencyFormat =
                NumberFormat.getCurrencyInstance(
                        new Locale("en", "IN")
                );

        return currencyFormat.format(amount);
    }

    private String formatDateTime(
            LocalDateTime dateTime
    ) {
        if (dateTime == null) {
            return "-";
        }

        return dateTime.format(DATE_FORMAT);
    }
}