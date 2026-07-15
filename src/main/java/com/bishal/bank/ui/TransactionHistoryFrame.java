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

import com.bishal.bank.model.TransactionRecord;
import com.bishal.bank.model.User;
import com.bishal.bank.service.TransactionHistoryService;

public final class TransactionHistoryFrame extends JFrame {

    private static final long serialVersionUID = 1L;

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern(
                    "dd-MM-yyyy HH:mm:ss"
            );

    private final User customer;

    private final TransactionHistoryService
            historyService;

    private final DefaultTableModel tableModel;

    private final JTable transactionTable;

    private final JLabel statusLabel;

    private final JButton refreshButton;

    public TransactionHistoryFrame(
            User customer
    ) {
        this.customer = customer;

        historyService =
                new TransactionHistoryService();

        tableModel =
                new DefaultTableModel(
                        new Object[] {
                            "Date and Time",
                            "Reference Number",
                            "Type",
                            "Direction",
                            "Other Account",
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
                        "Loading transaction history...",
                        SwingConstants.CENTER
                );

        refreshButton =
                new JButton("Refresh");

        configureFrame();
        buildInterface();
        registerEvents();

        loadTransactionHistory();
    }

    private void configureFrame() {

        setTitle(
                "SecureBank - Transaction History"
        );

        setDefaultCloseOperation(
                JFrame.DISPOSE_ON_CLOSE
        );

        setSize(1200, 650);

        setMinimumSize(
                new Dimension(950, 520)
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
                        "Transaction History",
                        SwingConstants.CENTER
                );

        titleLabel.setFont(
                new Font(
                        Font.SANS_SERIF,
                        Font.BOLD,
                        28
                )
        );

        JLabel customerLabel =
                new JLabel(
                        "Customer: "
                                + customer.getFullName(),
                        SwingConstants.CENTER
                );

        JPanel headingPanel =
                new JPanel(
                        new BorderLayout(5, 8)
                );

        headingPanel.add(
                titleLabel,
                BorderLayout.CENTER
        );

        headingPanel.add(
                customerLabel,
                BorderLayout.SOUTH
        );

        transactionTable.setRowHeight(28);

        transactionTable.setAutoCreateRowSorter(
                true
        );

        transactionTable.getTableHeader()
                .setReorderingAllowed(false);

        transactionTable.getColumnModel()
                .getColumn(0)
                .setPreferredWidth(145);

        transactionTable.getColumnModel()
                .getColumn(1)
                .setPreferredWidth(210);

        transactionTable.getColumnModel()
                .getColumn(4)
                .setPreferredWidth(180);

        transactionTable.getColumnModel()
                .getColumn(7)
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
                headingPanel,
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
                event -> loadTransactionHistory()
        );
    }

    private void loadTransactionHistory() {

        refreshButton.setEnabled(false);

        statusLabel.setText(
                "Loading transaction history..."
        );

        SwingWorker<List<TransactionRecord>, Void> worker =
                new SwingWorker<>() {

                    @Override
                    protected List<TransactionRecord>
                    doInBackground()
                            throws Exception {

                        return historyService.getHistory(
                                customer.getUserId()
                        );
                    }

                    @Override
                    protected void done() {

                        try {
                            List<TransactionRecord> history =
                                    get();

                            tableModel.setRowCount(0);

                            for (
                                TransactionRecord transaction
                                    : history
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
                                            transaction
                                                    .getDirection(),
                                            transaction
                                                    .getCounterpartyAccount(),
                                            formatCurrency(
                                                    transaction
                                                            .getAmount()
                                            ),
                                            transaction
                                                    .getTransactionStatus(),
                                            transaction
                                                    .getDescription()
                                        }
                                );
                            }

                            if (history.isEmpty()) {
                                statusLabel.setText(
                                        "No transactions found."
                                );
                            } else {
                                statusLabel.setText(
                                        history.size()
                                                + " transaction(s) found."
                                );
                            }

                        } catch (Exception exception) {

                            statusLabel.setText(
                                    "Unable to load transaction history."
                            );

                            JOptionPane.showMessageDialog(
                                    TransactionHistoryFrame.this,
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

    private String formatCurrency(
            BigDecimal amount
    ) {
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