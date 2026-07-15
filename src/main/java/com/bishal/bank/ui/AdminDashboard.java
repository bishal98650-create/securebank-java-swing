package com.bishal.bank.ui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.util.List;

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

import com.bishal.bank.model.OperationResult;
import com.bishal.bank.model.User;
import com.bishal.bank.service.AdminService;

public final class AdminDashboard extends JFrame {

    private static final long serialVersionUID = 1L;

    private final User admin;
    private final AdminService adminService;

    private final DefaultTableModel tableModel;
    private final JTable customerTable;

    private final JButton refreshButton;
    private final JButton approveButton;
    private final JButton rejectButton;

    private final JLabel statusLabel;

    public AdminDashboard(User user) {

        admin = user;
        adminService = new AdminService();

        tableModel =
                new DefaultTableModel(
                        new Object[] {
                            "User ID",
                            "Full Name",
                            "Email",
                            "Phone",
                            "Account Type",
                            "Status"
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

        customerTable = new JTable(tableModel);

        refreshButton = new JButton("Refresh");
        approveButton = new JButton("Approve Customer");
        rejectButton = new JButton("Reject Customer");

        statusLabel =
                new JLabel(
                        "Loading pending registrations...",
                        SwingConstants.CENTER
                );

        configureFrame();
        buildInterface();
        registerEvents();

        loadPendingCustomers();
    }

    private void configureFrame() {

        setTitle(
                "SecureBank - Administrator Dashboard"
        );

        setDefaultCloseOperation(
                JFrame.EXIT_ON_CLOSE
        );

        setSize(1050, 650);

        setMinimumSize(
                new Dimension(900, 550)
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
                        "Administrator Dashboard",
                        SwingConstants.CENTER
                );

        titleLabel.setFont(
                new Font(
                        Font.SANS_SERIF,
                        Font.BOLD,
                        28
                )
        );

        JLabel adminLabel =
                new JLabel(
                        "Logged in as: "
                                + admin.getFullName(),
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
                adminLabel,
                BorderLayout.SOUTH
        );

        customerTable.setRowHeight(28);
        customerTable.setSelectionMode(
                javax.swing.ListSelectionModel
                        .SINGLE_SELECTION
        );

        customerTable.getTableHeader().setReorderingAllowed(
                false
        );

        JScrollPane scrollPane =
                new JScrollPane(customerTable);

        scrollPane.setBorder(
                BorderFactory.createTitledBorder(
                        "Pending Customer Registrations"
                )
        );

        JButton manageCustomersButton =
        new JButton("Manage Customers");

        manageCustomersButton.addActionListener(
        event -> {
            CustomerManagementFrame managementFrame =
                    new CustomerManagementFrame(admin);

            managementFrame.setVisible(true);
        }
        );

        JButton transactionsButton =
        new JButton("View All Transactions");

        transactionsButton.addActionListener(
        event -> {
            AdminTransactionFrame transactionFrame =
                    new AdminTransactionFrame();

            transactionFrame.setVisible(true);
        }
        );

        JButton auditLogsButton =
        new JButton("View Audit Logs");

        auditLogsButton.addActionListener(
        event -> {
            AuditLogFrame auditLogFrame =
                    new AuditLogFrame();

            auditLogFrame.setVisible(true);
        }
        );

        JButton logoutButton =
                new JButton("Logout");

        JPanel actionPanel =
                new JPanel(
                        new FlowLayout(
                                FlowLayout.CENTER,
                                12,
                                5
                        )
                );

        actionPanel.add(refreshButton);
        actionPanel.add(approveButton);
        actionPanel.add(rejectButton);
        actionPanel.add(manageCustomersButton);
        actionPanel.add(transactionsButton);
        actionPanel.add(auditLogsButton);
        actionPanel.add(logoutButton);

        JPanel bottomPanel =
                new JPanel(
                        new BorderLayout(5, 10)
                );

        bottomPanel.add(
                statusLabel,
                BorderLayout.NORTH
        );

        bottomPanel.add(
                actionPanel,
                BorderLayout.SOUTH
        );

        logoutButton.addActionListener(event -> {
            dispose();
            new LoginFrame().setVisible(true);
        });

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
                event -> loadPendingCustomers()
        );

        approveButton.addActionListener(
                event -> approveSelectedCustomer()
        );

        rejectButton.addActionListener(
                event -> rejectSelectedCustomer()
        );
    }

    private void loadPendingCustomers() {

        setActionButtonsEnabled(false);

        statusLabel.setText(
                "Loading pending registrations..."
        );

        SwingWorker<List<User>, Void> worker =
                new SwingWorker<>() {

                    @Override
                    protected List<User> doInBackground()
                            throws Exception {

                        return adminService
                                .getPendingCustomers();
                    }

                    @Override
                    protected void done() {

                        try {
                            List<User> customers = get();

                            tableModel.setRowCount(0);

                            for (User customer : customers) {

                                tableModel.addRow(
                                        new Object[] {
                                            customer.getUserId(),
                                            customer.getFullName(),
                                            customer.getEmail(),
                                            customer.getPhone(),
                                            customer.getRequestedAccountType(),
                                            customer.getStatus()
                                        }
                                );
                            }

                            if (customers.isEmpty()) {
                                statusLabel.setText(
                                        "No pending customer registrations."
                                );
                            } else {
                                statusLabel.setText(
                                        customers.size()
                                                + " pending registration(s)."
                                );
                            }

                        } catch (Exception exception) {

                            statusLabel.setText(
                                    "Unable to load customers."
                            );

                            JOptionPane.showMessageDialog(
                                    AdminDashboard.this,
                                    exception.getMessage(),
                                    "Loading Failed",
                                    JOptionPane.ERROR_MESSAGE
                            );

                        } finally {
                            setActionButtonsEnabled(true);
                        }
                    }
                };

        worker.execute();
    }

    private void approveSelectedCustomer() {

        Long userId = getSelectedUserId();

        if (userId == null) {
            showSelectionMessage();
            return;
        }

        int confirmation =
                JOptionPane.showConfirmDialog(
                        this,
                        "Approve this customer and create "
                                + "a bank account?",
                        "Confirm Approval",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.QUESTION_MESSAGE
                );

        if (confirmation != JOptionPane.YES_OPTION) {
            return;
        }

        processCustomerAction(
                userId,
                true
        );
    }

    private void rejectSelectedCustomer() {

        Long userId = getSelectedUserId();

        if (userId == null) {
            showSelectionMessage();
            return;
        }

        int confirmation =
                JOptionPane.showConfirmDialog(
                        this,
                        "Reject this customer registration?",
                        "Confirm Rejection",
                        JOptionPane.YES_NO_OPTION,
                        JOptionPane.WARNING_MESSAGE
                );

        if (confirmation != JOptionPane.YES_OPTION) {
            return;
        }

        processCustomerAction(
                userId,
                false
        );
    }

    private void processCustomerAction(
            long userId,
            boolean approve
    ) {
        setActionButtonsEnabled(false);

        statusLabel.setText(
                approve
                        ? "Approving customer..."
                        : "Rejecting customer..."
        );

        SwingWorker<OperationResult, Void> worker =
                new SwingWorker<>() {

                    @Override
                    protected OperationResult
                    doInBackground() {

                        if (approve) {
                            return adminService.approveCustomer(
                                    admin.getUserId(),
                                    userId
                            );
                        }

                        return adminService.rejectCustomer(
                                admin.getUserId(),
                                userId
                        );
                    }

                    @Override
                    protected void done() {

                        try {
                            OperationResult result = get();

                            JOptionPane.showMessageDialog(
                                    AdminDashboard.this,
                                    result.getMessage(),
                                    result.isSuccessful()
                                            ? "Operation Successful"
                                            : "Operation Failed",
                                    result.isSuccessful()
                                            ? JOptionPane.INFORMATION_MESSAGE
                                            : JOptionPane.ERROR_MESSAGE
                            );

                            if (result.isSuccessful()) {
                                loadPendingCustomers();
                            } else {
                                statusLabel.setText(
                                        "Operation failed."
                                );

                                setActionButtonsEnabled(true);
                            }

                        } catch (Exception exception) {

                            JOptionPane.showMessageDialog(
                                    AdminDashboard.this,
                                    exception.getMessage(),
                                    "Unexpected Error",
                                    JOptionPane.ERROR_MESSAGE
                            );

                            statusLabel.setText(
                                    "Unexpected error occurred."
                            );

                            setActionButtonsEnabled(true);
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

    private void showSelectionMessage() {

        JOptionPane.showMessageDialog(
                this,
                "Select one customer from the table first.",
                "No Customer Selected",
                JOptionPane.WARNING_MESSAGE
        );
    }

    private void setActionButtonsEnabled(
            boolean enabled
    ) {
        refreshButton.setEnabled(enabled);
        approveButton.setEnabled(enabled);
        rejectButton.setEnabled(enabled);
    }
}