package main;

import database.DBConnection;
import ui.Dashboard;

import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        // Initialize Database connections and tables
        System.out.println("Initializing Database...");
        DBConnection.initializeDatabase();

        // Launch UI
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception e) {
                System.err.println("Could not set system look and feel: " + e.getMessage());
            }

            Dashboard dashboard = new Dashboard();
            dashboard.setVisible(true);
        });
    }
}
