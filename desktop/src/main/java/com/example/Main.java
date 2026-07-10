package com.example;

import com.example.db.DBConnection;
import com.example.ui.DBConnectionFrame;
import com.example.ui.LoginFrame;
import com.formdev.flatlaf.FlatDarkLaf;
import java.sql.Connection;

public class Main {
    public static void main(String[] args) {
        // Initialize modern FlatLaf Dark theme
        try {
            FlatDarkLaf.setup();
        } catch (Exception e) {
            System.err.println("Failed to initialize FlatLaf Look and Feel: " + e.getMessage());
        }

        // Check if we can connect with saved database properties
        Connection conn = DBConnection.getConnection();
        if (conn != null) {
            System.out.println("Connection established. Launching login portal...");
            new LoginFrame();
        } else {
            System.out.println("Database connection failed. Launching configuration setup...");
            new DBConnectionFrame();
        }
    }
}