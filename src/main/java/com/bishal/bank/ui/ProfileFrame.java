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
import com.bishal.bank.service.ProfileService;

public final class ProfileFrame extends JFrame {

    private static final long serialVersionUID = 1L;

    private final User customer;
    private final ProfileService profileService;

    private final JTextField nameField;
    private final JTextField emailField;
    private final JTextField phoneField;

    private final JLabel statusLabel;
    private final JButton saveButton;

    public ProfileFrame(
            User customer
    ) {
        this.customer = customer;

        profileService = new ProfileService();

        nameField = new JTextField();
        emailField = new JTextField();
        phoneField = new JTextField();

        emailField.setEditable(false);

        statusLabel =
                new JLabel(
                        "Loading profile...",
                        JLabel.CENTER
                );

        saveButton =
                new JButton("Save Changes");

        configureFrame();
        buildInterface();
        registerEvents();

        loadProfile();
    }

    private void configureFrame() {

        setTitle("SecureBank - My Profile");

        setDefaultCloseOperation(
                JFrame.DISPOSE_ON_CLOSE
        );

        setSize(620, 450);

        setMinimumSize(
                new Dimension(560, 420)
        );

        setLocationRelativeTo(null);
    }

    private void buildInterface() {

        JLabel headingLabel =
                new JLabel(
                        "Customer Profile",
                        JLabel.CENTER
                );

        JPanel formPanel =
                new JPanel(
                        new GridLayout(
                                3,
                                2,
                                15,
                                22
                        )
                );

        formPanel.setBorder(
                BorderFactory.createEmptyBorder(
                        45,
                        60,
                        35,
                        60
                )
        );

        formPanel.add(new JLabel("Full Name:"));
        formPanel.add(nameField);

        formPanel.add(new JLabel("Email:"));
        formPanel.add(emailField);

        formPanel.add(new JLabel("Phone Number:"));
        formPanel.add(phoneField);

        JButton changePasswordButton =
                new JButton("Change Password");

        changePasswordButton.addActionListener(
                event -> {
                    ChangePasswordFrame passwordFrame =
                            new ChangePasswordFrame(
                                    customer.getUserId()
                            );

                    passwordFrame.setVisible(true);
                }
        );

        JButton closeButton =
                new JButton("Close");

        closeButton.addActionListener(
                event -> dispose()
        );

        JPanel buttonPanel = new JPanel();

        buttonPanel.add(saveButton);
        buttonPanel.add(changePasswordButton);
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

        add(headingLabel, BorderLayout.NORTH);
        add(formPanel, BorderLayout.CENTER);
        add(bottomPanel, BorderLayout.SOUTH);
    }

    private void registerEvents() {

        saveButton.addActionListener(
                event -> saveProfile()
        );
    }

    private void loadProfile() {

        saveButton.setEnabled(false);

        statusLabel.setText(
                "Loading profile..."
        );

        SwingWorker<User, Void> worker =
                new SwingWorker<>() {

                    @Override
                    protected User doInBackground()
                            throws Exception {

                        return profileService.getProfile(
                                customer.getUserId()
                        );
                    }

                    @Override
                    protected void done() {

                        try {
                            User profile = get();

                            if (profile == null) {

                                statusLabel.setText(
                                        "Customer profile was not found."
                                );

                                return;
                            }

                            nameField.setText(
                                    profile.getFullName()
                            );

                            emailField.setText(
                                    profile.getEmail()
                            );

                            phoneField.setText(
                                    profile.getPhone()
                            );

                            statusLabel.setText(
                                    "Profile loaded successfully."
                            );

                        } catch (Exception exception) {

                            statusLabel.setText(
                                    "Unable to load profile."
                            );

                            JOptionPane.showMessageDialog(
                                    ProfileFrame.this,
                                    exception.getMessage(),
                                    "Loading Failed",
                                    JOptionPane.ERROR_MESSAGE
                            );

                        } finally {
                            saveButton.setEnabled(true);
                        }
                    }
                };

        worker.execute();
    }

    private void saveProfile() {

        saveButton.setEnabled(false);

        statusLabel.setText(
                "Updating profile..."
        );

        SwingWorker<OperationResult, Void> worker =
                new SwingWorker<>() {

                    @Override
                    protected OperationResult
                    doInBackground() {

                        return profileService.updateProfile(
                                customer.getUserId(),
                                nameField.getText(),
                                phoneField.getText()
                        );
                    }

                    @Override
                    protected void done() {

                        try {
                            OperationResult result = get();

                            JOptionPane.showMessageDialog(
                                    ProfileFrame.this,
                                    result.getMessage(),
                                    result.isSuccessful()
                                            ? "Profile Updated"
                                            : "Profile Update Failed",
                                    result.isSuccessful()
                                            ? JOptionPane.INFORMATION_MESSAGE
                                            : JOptionPane.ERROR_MESSAGE
                            );

                            statusLabel.setText(
                                    result.isSuccessful()
                                            ? "Profile updated. "
                                                + "Login again to refresh the name."
                                            : "Profile update failed."
                            );

                        } catch (Exception exception) {

                            statusLabel.setText(
                                    "Unexpected error occurred."
                            );

                            JOptionPane.showMessageDialog(
                                    ProfileFrame.this,
                                    exception.getMessage(),
                                    "Unexpected Error",
                                    JOptionPane.ERROR_MESSAGE
                            );

                        } finally {
                            saveButton.setEnabled(true);
                        }
                    }
                };

        worker.execute();
    }
}