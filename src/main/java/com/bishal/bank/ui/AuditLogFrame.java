package com.bishal.bank.ui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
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

import com.bishal.bank.model.AuditLogRecord;
import com.bishal.bank.service.AuditLogService;

public final class AuditLogFrame extends JFrame {

    private static final long serialVersionUID = 1L;

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern(
                    "dd-MM-yyyy HH:mm:ss"
            );

    private final AuditLogService auditLogService;
    private final DefaultTableModel tableModel;
    private final JTable auditTable;
    private final JLabel statusLabel;
    private final JButton refreshButton;

    public AuditLogFrame() {

        auditLogService = new AuditLogService();

        tableModel =
                new DefaultTableModel(
                        new Object[] {
                            "Audit ID",
                            "Date and Time",
                            "Admin Name",
                            "Admin Email",
                            "Action",
                            "Details"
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

        auditTable = new JTable(tableModel);

        statusLabel =
                new JLabel(
                        "Loading audit logs...",
                        SwingConstants.CENTER
                );

        refreshButton =
                new JButton("Refresh");

        configureFrame();
        buildInterface();
        registerEvents();

        loadAuditLogs();
    }

    private void configureFrame() {

        setTitle("SecureBank - Audit Logs");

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
                        "Administrator Audit Logs",
                        SwingConstants.CENTER
                );

        titleLabel.setFont(
                new Font(
                        Font.SANS_SERIF,
                        Font.BOLD,
                        28
                )
        );

        auditTable.setRowHeight(28);
        auditTable.setAutoCreateRowSorter(true);

        auditTable.getTableHeader()
                .setReorderingAllowed(false);

        auditTable.getColumnModel()
                .getColumn(1)
                .setPreferredWidth(150);

        auditTable.getColumnModel()
                .getColumn(5)
                .setPreferredWidth(400);

        JScrollPane scrollPane =
                new JScrollPane(auditTable);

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
                event -> loadAuditLogs()
        );
    }

    private void loadAuditLogs() {

        refreshButton.setEnabled(false);

        statusLabel.setText(
                "Loading audit logs..."
        );

        SwingWorker<List<AuditLogRecord>, Void> worker =
                new SwingWorker<>() {

                    @Override
                    protected List<AuditLogRecord>
                    doInBackground() throws Exception {

                        return auditLogService
                                .getAllLogs();
                    }

                    @Override
                    protected void done() {

                        try {
                            List<AuditLogRecord> logs =
                                    get();

                            tableModel.setRowCount(0);

                            for (AuditLogRecord log : logs) {

                                tableModel.addRow(
                                        new Object[] {
                                            log.getAuditId(),
                                            formatDateTime(
                                                    log.getCreatedAt()
                                            ),
                                            valueOrDash(
                                                    log.getActorName()
                                            ),
                                            valueOrDash(
                                                    log.getActorEmail()
                                            ),
                                            log.getAction(),
                                            valueOrDash(
                                                    log.getDetails()
                                            )
                                        }
                                );
                            }

                            statusLabel.setText(
                                    logs.size()
                                            + " audit log(s) found."
                            );

                        } catch (Exception exception) {

                            statusLabel.setText(
                                    "Unable to load audit logs."
                            );

                            JOptionPane.showMessageDialog(
                                    AuditLogFrame.this,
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

    private String formatDateTime(
            LocalDateTime dateTime
    ) {
        if (dateTime == null) {
            return "-";
        }

        return dateTime.format(DATE_FORMAT);
    }
}