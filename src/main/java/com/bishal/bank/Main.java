package com.bishal.bank;

import javax.swing.JOptionPane;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;

import com.bishal.bank.config.AppInitializer;
import com.bishal.bank.model.OperationResult;
import com.bishal.bank.ui.LoginFrame;

public final class Main {

    private Main() {
    }

    public static void main(String[] args) {

        applySystemLookAndFeel();

        OperationResult initializationResult =
                AppInitializer.initialize();

        if (!initializationResult.isSuccessful()) {

            JOptionPane.showMessageDialog(
                    null,
                    initializationResult.getMessage(),
                    "Application Startup Failed",
                    JOptionPane.ERROR_MESSAGE
            );

            return;
        }

        SwingUtilities.invokeLater(() -> {

            LoginFrame loginFrame =
                    new LoginFrame();

            loginFrame.setVisible(true);
        });
    }

    private static void applySystemLookAndFeel() {

        try {
            UIManager.setLookAndFeel(
                    UIManager.getSystemLookAndFeelClassName()
            );

        } catch (Exception exception) {
            System.err.println(
                    "System appearance could not be applied: "
                            + exception.getMessage()
            );
        }
    }
}