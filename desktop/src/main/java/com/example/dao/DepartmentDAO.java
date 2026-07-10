package com.example.dao;

import com.example.db.DBConnection;
import com.example.model.Department;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class DepartmentDAO {
    public boolean addDepartment(String deptName, int userId) {
        String query = "INSERT INTO department (dept_name, user_id) VALUES (?, ?)";
        Connection conn = DBConnection.getConnection();
        if (conn == null) return false;
        try {
            PreparedStatement ps = conn.prepareStatement(query);
            ps.setString(1, deptName);
            ps.setInt(2, userId);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.out.println("Error adding department: " + e.getMessage());
            return false;
        }
    }

    public List<Department> getAllDepartments(int userId) {
        List<Department> list = new ArrayList<>();
        String query = "SELECT * FROM department WHERE user_id = ?";
        Connection conn = DBConnection.getConnection();
        if (conn == null) return list;
        try {
            PreparedStatement ps = conn.prepareStatement(query);
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(new Department(rs.getInt("dept_id"), rs.getString("dept_name")));
            }
        } catch (SQLException e) {
            System.out.println("Error fetching departments: " + e.getMessage());
        }
        return list;
    }

    public boolean updateDepartment(int deptId, String newName, int userId) {
        String query = "UPDATE department SET dept_name = ? WHERE dept_id = ? AND user_id = ?";
        Connection conn = DBConnection.getConnection();
        if (conn == null) return false;
        try {
            PreparedStatement ps = conn.prepareStatement(query);
            ps.setString(1, newName);
            ps.setInt(2, deptId);
            ps.setInt(3, userId);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.out.println("Error updating department: " + e.getMessage());
            return false;
        }
    }

    public boolean deleteDepartment(int deptId, int userId) {
        String query = "DELETE FROM department WHERE dept_id = ? AND user_id = ?";
        Connection conn = DBConnection.getConnection();
        if (conn == null) return false;
        try {
            PreparedStatement ps = conn.prepareStatement(query);
            ps.setInt(1, deptId);
            ps.setInt(2, userId);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.out.println("Error deleting department: " + e.getMessage());
            return false;
        }
    }
}