package com.bishal.bank.ui;

import java.awt.BorderLayout;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingWorker;

import com.bishal.bank.model.AuthenticationResult;
import com.bishal.bank.model.User;
import com.bishal.bank.service.AuthenticationService;

public final class LoginFrame extends JFrame {

    private static final long serialVersionUID = 1L;

    private final JTextField emailField;

    private final JPasswordField passwordField;

    private final JButton loginButton;

    private final AuthenticationService
            authenticationService;

    public LoginFrame() {

        authenticationService =
                new AuthenticationService();

        emailField = new JTextField();

        passwordField = new JPasswordField();

        loginButton = new JButton("Login");

        configureFrame();
        buildInterface();
        registerEvents();
    }

    private void configureFrame() {

        setTitle("SecureBank - Login");

        setDefaultCloseOperation(
                JFrame.EXIT_ON_CLOSE
        );

        setSize(560, 420);

        setMinimumSize(
                new Dimension(520, 390)
        );

        setLocationRelativeTo(null);
    }

    private void buildInterface() {

        JLabel titleLabel =
                new JLabel(
                        "SecureBank",
                        SwingConstants.CENTER
                );

        titleLabel.setFont(
                new Font(
                        Font.SANS_SERIF,
                        Font.BOLD,
                        34
                )
        );

        JLabel subtitleLabel =
                new JLabel(
                        "Online Banking Management System",
                        SwingConstants.CENTER
                );

        JPanel headingPanel =
                new JPanel(
                        new GridLayout(2, 1, 0, 8)
                );

        headingPanel.add(titleLabel);
        headingPanel.add(subtitleLabel);

        JPanel formPanel =
                new JPanel(
                        new GridLayout(
                                2,
                                2,
                                14,
                                18
                        )
                );

        formPanel.setBorder(
                BorderFactory.createEmptyBorder(
                        35,
                        55,
                        30,
                        55
                )
        );

        formPanel.add(new JLabel("Email:"));
        formPanel.add(emailField);

        formPanel.add(new JLabel("Password:"));
        formPanel.add(passwordField);

        JButton registerButton =
                new JButton("Create Customer Account");

        registerButton.addActionListener(event -> {
            dispose();
            new RegisterFrame().setVisible(true);
        });

        JPanel buttonPanel = new JPanel();

        buttonPanel.add(loginButton);
        buttonPanel.add(registerButton);

        add(headingPanel, BorderLayout.NORTH);
        add(formPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);
    }

    private void registerEvents() {

        loginButton.addActionListener(
                event -> performLogin()
        );

        passwordField.addActionListener(
                event -> performLogin()
        );
    }

    private void performLogin() {

        loginButton.setEnabled(false);

        String password =
                new String(
                        passwordField.getPassword()
                );

        SwingWorker<AuthenticationResult, Void> worker =
                new SwingWorker<>() {

                    @Override
                    protected AuthenticationResult
                    doInBackground() {

                        return authenticationService.login(
                                emailField.getText(),
                                password
                        );
                    }

                    @Override
                    protected void done() {

                        try {
                            AuthenticationResult result =
                                    get();

                            if (!result.isSuccessful()) {

                                JOptionPane.showMessageDialog(
                                        LoginFrame.this,
                                        result.getMessage(),
                                        "Login Failed",
                                        JOptionPane.ERROR_MESSAGE
                                );

                                return;
                            }

                            User user = result.getUser();

                            dispose();

                            if ("ADMIN".equals(user.getRole())) {

                                new AdminDashboard(user)
                                        .setVisible(true);

                            } else {

                                new CustomerDashboard(user)
                                        .setVisible(true);
                            }

                        } catch (Exception exception) {

                            JOptionPane.showMessageDialog(
                                    LoginFrame.this,
                                    exception.getMessage(),
                                    "Unexpected Error",
                                    JOptionPane.ERROR_MESSAGE
                            );

                        } finally {
                            loginButton.setEnabled(true);
                        }
                    }
                };

        worker.execute();
    }
}