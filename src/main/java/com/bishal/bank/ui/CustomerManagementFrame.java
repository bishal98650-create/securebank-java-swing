package com.bishal.bank.ui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.math.BigDecimal;
import java.text.NumberFormat;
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
import javax.swing.ListSelectionModel;
import javax.swing.SwingConstants;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;

import com.bishal.bank.model.CustomerAccountRecord;
import com.bishal.bank.model.OperationResult;
import com.bishal.bank.model.User;
import com.bishal.bank.service.CustomerManagementService;

public final class CustomerManagementFrame extends JFrame {

    private static final long serialVersionUID = 1L;

    private final User admin;

    private final CustomerManagementService customerService;

    private final DefaultTableModel tableModel;
    private final JTable customerTable;

    private final JButton refreshButton;
    private final JButton blockButton;
    private final JButton unblockButton;

    private final JLabel statusLabel;

    public CustomerManagementFrame(
            User admin
    ) {
        this.admin = admin;

        customerService =
                new CustomerManagementService();

        tableModel =
                new DefaultTableModel(
                        new Object[] {
                            "User ID",
                            "Full Name",
                            "Email",
                            "Phone",
                            "Account Number",
                            "Account Type",
                            "Balance",
                            "User Status",
                            "Account Status"
                        },
                        0
                ) {
                    private static final long serialVersionUID = 1L;

                    @Override
                    public boolean isCellEditable(
                            int row,
                            int column
                    ) {
                        return false;
                    }
                };

        customerTable =
                new JTable(tableModel);

        refreshButton =
                new JButton("Refresh");

        blockButton =
                new JButton("Block Customer");

        unblockButton =
                new JButton("Unblock Customer");

        statusLabel =
                new JLabel(
                        "Loading customers...",
                        SwingConstants.CENTER
                );

        configureFrame();
        buildInterface();
        registerEvents();

        loadCustomers();
    }

    private void configureFrame() {

        setTitle(
                "SecureBank - Customer Management"
        );

        setDefaultCloseOperation(
                JFrame.DISPOSE_ON_CLOSE
        );

        setSize(1250, 680);

        setMinimumSize(
                new Dimension(1000, 550)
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
                        "Customer Account Management",
                        SwingConstants.CENTER
                );

        titleLabel.setFont(
                new Font(
                        Font.SANS_SERIF,
                        Font.BOLD,
                        28
                )
        );

        customerTable.setRowHeight(28);

        customerTable.setAutoCreateRowSorter(
                true
        );

        customerTable.setSelectionMode(
                ListSelectionModel.SINGLE_SELECTION
        );

        customerTable.getTableHeader()
                .setReorderingAllowed(false);

        JScrollPane scrollPane =
                new JScrollPane(customerTable);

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
        buttonPanel.add(blockButton);
        buttonPanel.add(unblockButton);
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
                event -> loadCustomers()
        );

        blockButton.addActionListener(
                event -> processSelectedCustomer(true)
        );

        unblockButton.addActionListener(
                event -> processSelectedCustomer(false)
        );
    }

    private void loadCustomers() {

        setButtonsEnabled(false);

        statusLabel.setText(
                "Loading customers..."
        );

        SwingWorker<
                List<CustomerAccountRecord>,
                Void
        > worker = new SwingWorker<>() {

            @Override
            protected List<CustomerAccountRecord>
            doInBackground() throws Exception {

                return customerService
                        .getAllCustomers();
            }

            @Override
            protected void done() {

                try {
                    List<CustomerAccountRecord> customers =
                            get();

                    tableModel.setRowCount(0);

                    for (
                        CustomerAccountRecord customer
                            : customers
                    ) {
                        tableModel.addRow(
                                new Object[] {
                                    customer.getUserId(),
                                    customer.getFullName(),
                                    customer.getEmail(),
                                    customer.getPhone(),
                                    valueOrDash(
                                            customer.getAccountNumber()
                                    ),
                                    valueOrDash(
                                            customer.getAccountType()
                                    ),
                                    formatCurrency(
                                            customer.getBalance()
                                    ),
                                    customer.getUserStatus(),
                                    valueOrDash(
                                            customer.getAccountStatus()
                                    )
                                }
                        );
                    }

                    statusLabel.setText(
                            customers.size()
                                    + " customer(s) found."
                    );

                } catch (Exception exception) {

                    statusLabel.setText(
                            "Unable to load customers."
                    );

                    JOptionPane.showMessageDialog(
                            CustomerManagementFrame.this,
                            exception.getMessage(),
                            "Loading Failed",
                            JOptionPane.ERROR_MESSAGE
                    );

                } finally {
                    setButtonsEnabled(true);
                }
            }
        };

        worker.execute();
    }

    private void processSelectedCustomer(
            boolean block
    ) {
        Long userId =
                getSelectedUserId();

        if (userId == null) {

            JOptionPane.showMessageDialog(
                    this,
                    "Select one customer from the table first.",
                    "No Customer Selected",
                    JOptionPane.WARNING_MESSAGE
            );

            return;
        }

        int confirmation =
                JOptionPane.showConfirmDialog(
                        this,
                        block
                                ? "Block this customer account?"
                                : "Unblock this customer account?",
                        block
                                ? "Confirm Block"
                                : "Confirm Unblock",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.QUESTION_MESSAGE
                );

        if (confirmation != JOptionPane.YES_OPTION) {
            return;
        }

        setButtonsEnabled(false);

        statusLabel.setText(
                block
                        ? "Blocking customer..."
                        : "Unblocking customer..."
        );

        SwingWorker<OperationResult, Void> worker =
                new SwingWorker<>() {

                    @Override
                    protected OperationResult
                    doInBackground() {

                        if (block) {
                            return customerService
                                    .blockCustomer(
                                            admin.getUserId(),
                                            userId
                                    );
                        }

                        return customerService
                                .unblockCustomer(
                                        admin.getUserId(),
                                        userId
                                );
                    }

                    @Override
                    protected void done() {

                        try {
                            OperationResult result =
                                    get();

                            JOptionPane.showMessageDialog(
                                    CustomerManagementFrame.this,
                                    result.getMessage(),
                                    result.isSuccessful()
                                            ? "Operation Successful"
                                            : "Operation Failed",
                                    result.isSuccessful()
                                            ? JOptionPane.INFORMATION_MESSAGE
                                            : JOptionPane.ERROR_MESSAGE
                            );

                            if (result.isSuccessful()) {

                                loadCustomers();

                            } else {

                                statusLabel.setText(
                                        "Operation failed."
                                );

                                setButtonsEnabled(true);
                            }

                        } catch (Exception exception) {

                            JOptionPane.showMessageDialog(
                                    CustomerManagementFrame.this,
                                    exception.getMessage(),
                                    "Unexpected Error",
                                    JOptionPane.ERROR_MESSAGE
                            );

                            statusLabel.setText(
                                    "Unexpected error occurred."
                            );

                            setButtonsEnabled(true);
                        }
                    }
                };

        worker.execute();
    }

    private Long getSelectedUserId() {

        int selectedRow =
                customerTable.getSelectedRow();

        if (selectedRow == -1) {
            return null;
        }

        int modelRow =
                customerTable.convertRowIndexToModel(
                        selectedRow
                );

        Object value =
                tableModel.getValueAt(
                        modelRow,
                        0
                );

        if (value instanceof Number number) {
            return number.longValue();
        }

        return Long.parseLong(
                String.valueOf(value)
        );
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

    private void setButtonsEnabled(
            boolean enabled
    ) {
        refreshButton.setEnabled(enabled);
        blockButton.setEnabled(enabled);
        unblockButton.setEnabled(enabled);
    }
}