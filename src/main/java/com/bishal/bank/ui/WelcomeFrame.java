package com.bishal.bank.ui;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JProgressBar;
import javax.swing.SwingConstants;
import javax.swing.SwingWorker;

import com.bishal.bank.model.DatabaseStatus;
import com.bishal.bank.service.DatabaseHealthService;

public final class WelcomeFrame extends JFrame {

    private static final long serialVersionUID = 1L;

    private final DatabaseHealthService
            databaseHealthService;

    private final JLabel connectionValueLabel;

    private final JLabel databaseValueLabel;

    private final JLabel versionValueLabel;

    private final JLabel timeValueLabel;

    private final JButton testConnectionButton;

    private final JProgressBar progressBar;

    public WelcomeFrame() {

        databaseHealthService =
                new DatabaseHealthService();

        connectionValueLabel =
                new JLabel(
                        "Not tested",
                        SwingConstants.CENTER
                );

        databaseValueLabel =
                new JLabel("-");

        versionValueLabel =
                new JLabel("-");

        timeValueLabel =
                new JLabel("-");

        testConnectionButton =
                new JButton(
                        "Test MySQL Connection"
                );

        progressBar =
                new JProgressBar();

        configureFrame();
        createUserInterface();
        registerEvents();
    }

    private void configureFrame() {

        setTitle(
                "SecureBank - Online Banking Management System"
        );

        setDefaultCloseOperation(
                JFrame.EXIT_ON_CLOSE
        );

        setSize(
                850,
                550
        );

        setMinimumSize(
                new Dimension(
                        720,
                        480
                )
        );

        setLocationRelativeTo(null);
    }

    private void createUserInterface() {

        JPanel rootPanel =
                new JPanel(
                        new BorderLayout(
                                20,
                                24
                        )
                );

        rootPanel.setBackground(
                new Color(
                        238,
                        243,
                        248
                )
        );

        rootPanel.setBorder(
                BorderFactory.createEmptyBorder(
                        30,
                        40,
                        30,
                        40
                )
        );

        rootPanel.add(
                createHeaderPanel(),
                BorderLayout.NORTH
        );

        rootPanel.add(
                createStatusPanel(),
                BorderLayout.CENTER
        );

        rootPanel.add(
                createButtonPanel(),
                BorderLayout.SOUTH
        );

        setContentPane(rootPanel);
    }

    private JPanel createHeaderPanel() {

    JPanel headerPanel =
            new JPanel(
                    new GridLayout(
                            2,
                            1,
                            0,
                            8
                    )
            );

    headerPanel.setOpaque(false);

    JLabel titleLabel =
            new JLabel(
                    "SecureBank",
                    SwingConstants.CENTER
            );

    titleLabel.setFont(
            new Font(
                    Font.SANS_SERIF,
                    Font.BOLD,
                    36
            )
    );

    JLabel subtitleLabel =
            new JLabel(
                    "Online Banking Management System",
                    SwingConstants.CENTER
            );

    subtitleLabel.setFont(
            new Font(
                    Font.SANS_SERIF,
                    Font.PLAIN,
                    17
            )
    );

    headerPanel.add(titleLabel);
    headerPanel.add(subtitleLabel);

    return headerPanel;
}

    private JPanel createStatusPanel() {

        JPanel statusPanel =
                new JPanel(
                        new BorderLayout(
                                0,
                                20
                        )
                );

        statusPanel.setBackground(
                Color.WHITE
        );

        statusPanel.setBorder(
                BorderFactory.createCompoundBorder(

                        BorderFactory.createLineBorder(
                                new Color(
                                        210,
                                        220,
                                        232
                                )
                        ),

                        BorderFactory.createEmptyBorder(
                                25,
                                30,
                                25,
                                30
                        )
                )
        );

        connectionValueLabel.setFont(
                new Font(
                        Font.SANS_SERIF,
                        Font.BOLD,
                        17
                )
        );

        statusPanel.add(
                connectionValueLabel,
                BorderLayout.NORTH
        );

        JPanel detailsPanel =
                new JPanel(
                        new GridLayout(
                                3,
                                2,
                                15,
                                18
                        )
                );

        detailsPanel.setOpaque(false);

        detailsPanel.add(
                new JLabel("Selected Database:")
        );

        detailsPanel.add(
                databaseValueLabel
        );

        detailsPanel.add(
                new JLabel("MySQL Version:")
        );

        detailsPanel.add(
                versionValueLabel
        );

        detailsPanel.add(
                new JLabel("Server Time:")
        );

        detailsPanel.add(
                timeValueLabel
        );

        statusPanel.add(
                detailsPanel,
                BorderLayout.CENTER
        );

        progressBar.setIndeterminate(true);
        progressBar.setVisible(false);

        statusPanel.add(
                progressBar,
                BorderLayout.SOUTH
        );

        return statusPanel;
    }

    private JPanel createButtonPanel() {

        JPanel buttonPanel =
                new JPanel();

        buttonPanel.setOpaque(false);

        testConnectionButton.setFont(
                new Font(
                        Font.SANS_SERIF,
                        Font.BOLD,
                        15
                )
        );

        testConnectionButton.setPreferredSize(
                new Dimension(
                        250,
                        46
                )
        );

        buttonPanel.add(
                testConnectionButton
        );

        return buttonPanel;
    }

    private void registerEvents() {

        testConnectionButton.addActionListener(
                event -> testDatabaseConnection()
        );
    }

    private void testDatabaseConnection() {

        testConnectionButton.setEnabled(false);

        progressBar.setVisible(true);

        connectionValueLabel.setText(
                "Connecting to MySQL..."
        );

        SwingWorker<DatabaseStatus, Void> worker =

                new SwingWorker<>() {

                    @Override
                    protected DatabaseStatus
                    doInBackground() {

                        return databaseHealthService
                                .testDatabaseConnection();
                    }

                    @Override
                    protected void done() {

                        try {

                            DatabaseStatus status =
                                    get();

                            displayDatabaseStatus(status);

                        } catch (Exception exception) {

                            connectionValueLabel.setText(
                                    "Unexpected application error."
                            );

                            JOptionPane.showMessageDialog(
                                    WelcomeFrame.this,
                                    exception.getMessage(),
                                    "Unexpected Error",
                                    JOptionPane.ERROR_MESSAGE
                            );

                        } finally {

                            progressBar.setVisible(false);

                            testConnectionButton
                                    .setEnabled(true);
                        }
                    }
                };

        worker.execute();
    }

    private void displayDatabaseStatus(
            DatabaseStatus status
    ) {

        connectionValueLabel.setText(
                status.getMessage()
        );

        databaseValueLabel.setText(
                status.getDatabaseName()
        );

        versionValueLabel.setText(
                status.getServerVersion()
        );

        timeValueLabel.setText(
                status.getServerTime()
        );

        if (status.isSuccessful()) {

            connectionValueLabel.setForeground(
                    new Color(
                            18,
                            125,
                            67
                    )
            );

            JOptionPane.showMessageDialog(
                    this,
                    "Swing → Service → DAO → JDBC → MySQL\n"
                            + "connection is working successfully.",
                    "Connection Successful",
                    JOptionPane.INFORMATION_MESSAGE
            );

        } else {

            connectionValueLabel.setForeground(
                    new Color(
                            170,
                            35,
                            35
                    )
            );

            JOptionPane.showMessageDialog(
                    this,
                    status.getMessage(),
                    "Connection Failed",
                    JOptionPane.ERROR_MESSAGE
            );
        }
    }
}