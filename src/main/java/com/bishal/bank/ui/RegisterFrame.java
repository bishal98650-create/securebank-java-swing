package com.bishal.bank.ui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingWorker;

import com.bishal.bank.model.OperationResult;
import com.bishal.bank.service.RegistrationService;

public final class RegisterFrame extends JFrame {

    private static final long serialVersionUID = 1L;

    private final JTextField nameField;
    private final JTextField emailField;
    private final JTextField phoneField;

    private final JPasswordField passwordField;
    private final JPasswordField confirmPasswordField;

    private final JComboBox<String> accountTypeCombo;

    private final JButton registerButton;

    private final RegistrationService registrationService;

    public RegisterFrame() {

        registrationService =
                new RegistrationService();

        nameField = new JTextField();
        emailField = new JTextField();
        phoneField = new JTextField();

        passwordField =
                new JPasswordField();

        confirmPasswordField =
                new JPasswordField();

        accountTypeCombo =
                new JComboBox<>(
                        new String[] {
                            "SAVINGS",
                            "CURRENT"
                        }
                );

        registerButton =
                new JButton("Submit Registration");

        configureFrame();
        buildInterface();
        registerEvents();
    }

    private void configureFrame() {

        setTitle("SecureBank - Customer Registration");

        setDefaultCloseOperation(
                JFrame.EXIT_ON_CLOSE
        );

        setSize(600, 560);

        setMinimumSize(
                new Dimension(540, 520)
        );

        setLocationRelativeTo(null);
    }

    private void buildInterface() {

        JPanel formPanel =
                new JPanel(
                        new GridLayout(
                                6,
                                2,
                                12,
                                18
                        )
                );

        formPanel.setBorder(
                BorderFactory.createEmptyBorder(
                        30,
                        45,
                        25,
                        45
                )
        );

        formPanel.add(new JLabel("Full Name:"));
        formPanel.add(nameField);

        formPanel.add(new JLabel("Email:"));
        formPanel.add(emailField);

        formPanel.add(new JLabel("Phone Number:"));
        formPanel.add(phoneField);

        formPanel.add(new JLabel("Password:"));
        formPanel.add(passwordField);

        formPanel.add(new JLabel("Confirm Password:"));
        formPanel.add(confirmPasswordField);

        formPanel.add(new JLabel("Account Type:"));
        formPanel.add(accountTypeCombo);

        JButton backButton =
                new JButton("Back to Login");

        backButton.addActionListener(event -> {
            dispose();
            new LoginFrame().setVisible(true);
        });

        JPanel buttonPanel = new JPanel();

        buttonPanel.add(registerButton);
        buttonPanel.add(backButton);

        add(
                new JLabel(
                        "Create SecureBank Account",
                        JLabel.CENTER
                ),
                BorderLayout.NORTH
        );

        add(formPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private void registerEvents() {

        registerButton.addActionListener(
                event -> registerCustomer()
        );
    }

    private void registerCustomer() {

        registerButton.setEnabled(false);

        String password =
                new String(
                        passwordField.getPassword()
                );

        String confirmPassword =
                new String(
                        confirmPasswordField.getPassword()
                );

        String accountType =
                String.valueOf(
                        accountTypeCombo.getSelectedItem()
                );

        SwingWorker<OperationResult, Void> worker =
                new SwingWorker<>() {

                    @Override
                    protected OperationResult
                    doInBackground() {

                        return registrationService
                                .registerCustomer(
                                        nameField.getText(),
                                        emailField.getText(),
                                        phoneField.getText(),
                                        password,
                                        confirmPassword,
                                        accountType
                                );
                    }

                    @Override
                    protected void done() {

                        try {
                            OperationResult result = get();

                            JOptionPane.showMessageDialog(
                                    RegisterFrame.this,
                                    result.getMessage(),
                                    result.isSuccessful()
                                            ? "Registration Successful"
                                            : "Registration Failed",
                                    result.isSuccessful()
                                            ? JOptionPane.INFORMATION_MESSAGE
                                            : JOptionPane.ERROR_MESSAGE
                            );

                            if (result.isSuccessful()) {
                                dispose();

                                new LoginFrame()
                                        .setVisible(true);
                            }

                        } catch (Exception exception) {
                            JOptionPane.showMessageDialog(
                                    RegisterFrame.this,
                                    exception.getMessage(),
                                    "Unexpected Error",
                                    JOptionPane.ERROR_MESSAGE
                            );

                        } finally {
                            registerButton.setEnabled(true);
                        }
                    }
                };

        worker.execute();
    }
}