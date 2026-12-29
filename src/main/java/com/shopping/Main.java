package com.shopping;

import com.formdev.flatlaf.FlatLightLaf;
import com.shopping.config.AppConfig;
import com.shopping.config.DatabaseConfig;
import com.shopping.ui.auth.LoginFrame;
import com.shopping.util.ImageUtil;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import java.awt.Color;
import java.awt.GraphicsEnvironment;
import java.io.IOException;

/**
 * Application entry point.
 * Launches the modern FlatLaf Java Swing LoginFrame on the Event Dispatch Thread.
 */
public class Main {

    public static void main(String[] args) {
        try {
            ImageUtil.ensureImagesDir();
        } catch (IOException e) {
            System.err.println("[WARN] Could not initialize images directory: " + e.getMessage());
        }

        if (GraphicsEnvironment.isHeadless()) {
            DatabaseConfig.ConnectionStatus status = DatabaseConfig.testConnection();
            System.out.println(AppConfig.APP_NAME + " v" + AppConfig.APP_VERSION);
            System.out.println("DB URL : " + DatabaseConfig.getJdbcUrl());
            System.out.println("Status : " + (status.ok() ? "OK - " : "ERROR - ") + status.message());
            return;
        }

        FlatLightLaf.setup();
        UIManager.put("Button.arc", 8);
        UIManager.put("Component.arc", 8);
        UIManager.put("TextComponent.arc", 6);
        UIManager.put("TabbedPane.selectedBackground", Color.WHITE);

        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }
}
