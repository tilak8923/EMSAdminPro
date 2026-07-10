package com.example.dao;

import com.example.db.DBConnection;
import com.example.model.User;
import java.sql.*;

public class UserDAO {
    public User login(String username, String password) {
        String query = "SELECT * FROM users WHERE username = ? AND password = ?";
        Connection conn = DBConnection.getConnection();
        if (conn == null) {
            System.out.println("Error: Database not connected");
            return null;
        }
        try {
            PreparedStatement ps = conn.prepareStatement(query);
            ps.setString(1, username);
            ps.setString(2, password);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return new User(
                        rs.getInt("user_id"),
                        rs.getString("username"),
                        rs.getString("password"),
                        rs.getString("role")
                );
            }
        } catch (SQLException e) {
            System.out.println("Error during login query: " + e.getMessage());
        }
        return null;
    }

    public boolean register(String username, String password, String role) {
        Connection conn = DBConnection.getConnection();
        if (conn == null) {
            System.out.println("Error: Database not connected");
            return false;
        }

        // Check if username already exists
        String checkQuery = "SELECT COUNT(*) FROM users WHERE username = ?";
        try {
            PreparedStatement checkPs = conn.prepareStatement(checkQuery);
            checkPs.setString(1, username);
            ResultSet rs = checkPs.executeQuery();
            if (rs.next() && rs.getInt(1) > 0) {
                System.out.println("Registration failed: Username already exists");
                return false;
            }
        } catch (SQLException e) {
            System.out.println("Error checking username: " + e.getMessage());
            return false;
        }

        // Insert new user
        String insertQuery = "INSERT INTO users (username, password, role) VALUES (?, ?, ?)";
        try {
            PreparedStatement insertPs = conn.prepareStatement(insertQuery);
            insertPs.setString(1, username);
            insertPs.setString(2, password);
            insertPs.setString(3, role);
            insertPs.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.out.println("Error inserting user: " + e.getMessage());
            return false;
        }
    }
}