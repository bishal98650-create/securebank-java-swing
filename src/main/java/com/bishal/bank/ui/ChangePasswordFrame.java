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
import javax.swing.JPasswordField;
import javax.swing.SwingWorker;

import com.bishal.bank.model.OperationResult;
import com.bishal.bank.service.ProfileService;

public final class ChangePasswordFrame extends JFrame {

    private static final long serialVersionUID = 1L;

    private final long userId;
    private final ProfileService profileService;

    private final JPasswordField currentPasswordField;
    private final JPasswordField newPasswordField;
    private final JPasswordField confirmPasswordField;

    private final JButton changeButton;

    public ChangePasswordFrame(
            long userId
    ) {
        this.userId = userId;

        profileService = new ProfileService();

        currentPasswordField =
                new JPasswordField();

        newPasswordField =
                new JPasswordField();

        confirmPasswordField =
                new JPasswordField();

        changeButton =
                new JButton("Change Password");

        configureFrame();
        buildInterface();
        registerEvents();
    }

    private void configureFrame() {

        setTitle("SecureBank - Change Password");

        setDefaultCloseOperation(
                JFrame.DISPOSE_ON_CLOSE
        );

        setSize(560, 400);

        setMinimumSize(
                new Dimension(520, 370)
        );

        setLocationRelativeTo(null);
    }

    private void buildInterface() {

        JLabel headingLabel =
                new JLabel(
                        "Change Account Password",
                        JLabel.CENTER
                );

        JPanel formPanel =
                new JPanel(
                        new GridLayout(
                                3,
                                2,
                                15,
                                20
                        )
                );

        formPanel.setBorder(
                BorderFactory.createEmptyBorder(
                        45,
                        55,
                        35,
                        55
                )
        );

        formPanel.add(
                new JLabel("Current Password:")
        );

        formPanel.add(currentPasswordField);

        formPanel.add(
                new JLabel("New Password:")
        );

        formPanel.add(newPasswordField);

        formPanel.add(
                new JLabel("Confirm New Password:")
        );

        formPanel.add(confirmPasswordField);

        JButton cancelButton =
                new JButton("Cancel");

        cancelButton.addActionListener(
                event -> dispose()
        );

        JPanel buttonPanel = new JPanel();

        buttonPanel.add(changeButton);
        buttonPanel.add(cancelButton);

        add(headingLabel, BorderLayout.NORTH);
        add(formPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private void registerEvents() {

        changeButton.addActionListener(
                event -> changePassword()
        );

        confirmPasswordField.addActionListener(
                event -> changePassword()
        );
    }

    private void changePassword() {

        String currentPassword =
                new String(
                        currentPasswordField.getPassword()
                );

        String newPassword =
                new String(
                        newPasswordField.getPassword()
                );

        String confirmPassword =
                new String(
                        confirmPasswordField.getPassword()
                );

        changeButton.setEnabled(false);

        SwingWorker<OperationResult, Void> worker =
                new SwingWorker<>() {

                    @Override
                    protected OperationResult
                    doInBackground() {

                        return profileService.changePassword(
                                userId,
                                currentPassword,
                                newPassword,
                                confirmPassword
                        );
                    }

                    @Override
                    protected void done() {

                        try {
                            OperationResult result = get();

                            JOptionPane.showMessageDialog(
                                    ChangePasswordFrame.this,
                                    result.getMessage(),
                                    result.isSuccessful()
                                            ? "Password Changed"
                                            : "Password Change Failed",
                                    result.isSuccessful()
                                            ? JOptionPane.INFORMATION_MESSAGE
                                            : JOptionPane.ERROR_MESSAGE
                            );

                            if (result.isSuccessful()) {
                                dispose();
                            }

                        } catch (Exception exception) {

                            JOptionPane.showMessageDialog(
                                    ChangePasswordFrame.this,
                                    exception.getMessage(),
                                    "Unexpected Error",
                                    JOptionPane.ERROR_MESSAGE
                            );

                        } finally {
                            changeButton.setEnabled(true);
                        }
                    }
                };

        worker.execute();
    }
}