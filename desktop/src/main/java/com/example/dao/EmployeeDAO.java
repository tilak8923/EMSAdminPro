package com.example.dao;

import com.example.db.DBConnection;
import com.example.model.Employee;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class EmployeeDAO {
    public boolean addEmployee(String name, int deptId, double salary, String joinDate, int userId) {
        String query = "INSERT INTO employee (emp_name, dept_id, salary, join_date, user_id) VALUES (?, ?, ?, ?, ?)";
        Connection conn = DBConnection.getConnection();
        if (conn == null) return false;
        try {
            PreparedStatement ps = conn.prepareStatement(query);
            ps.setString(1, name);
            if (deptId > 0) {
                ps.setInt(2, deptId);
            } else {
                ps.setNull(2, Types.INTEGER);
            }
            ps.setDouble(3, salary);
            ps.setDate(4, Date.valueOf(joinDate));
            ps.setInt(5, userId);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.out.println("Error adding employee: " + e.getMessage());
            return false;
        }
    }

    public List<Employee> getAllEmployees(int userId) {
        List<Employee> list = new ArrayList<>();
        String query = "SELECT * FROM employee WHERE user_id = ?";
        Connection conn = DBConnection.getConnection();
        if (conn == null) return list;
        try {
            PreparedStatement ps = conn.prepareStatement(query);
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(new Employee(
                        rs.getInt("emp_id"),
                        rs.getString("emp_name"),
                        rs.getInt("dept_id"),
                        rs.getDouble("salary"),
                        rs.getString("join_date")
                ));
            }
        } catch (SQLException e) {
            System.out.println("Error fetching employees: " + e.getMessage());
        }
        return list;
    }

    public Employee getEmployeeById(int empId, int userId) {
        String query = "SELECT * FROM employee WHERE emp_id = ? AND user_id = ?";
        Connection conn = DBConnection.getConnection();
        if (conn == null) return null;
        try {
            PreparedStatement ps = conn.prepareStatement(query);
            ps.setInt(1, empId);
            ps.setInt(2, userId);
            ResultSet rs = ps.executeQuery();
            if (rs.next()) {
                return new Employee(
                        rs.getInt("emp_id"),
                        rs.getString("emp_name"),
                        rs.getInt("dept_id"),
                        rs.getDouble("salary"),
                        rs.getString("join_date")
                );
            }
        } catch (SQLException e) {
            System.out.println("Error fetching employee by ID: " + e.getMessage());
        }
        return null;
    }

    public boolean updateEmployee(int empId, String name, int deptId, double salary, int userId) {
        String query = "UPDATE employee SET emp_name = ?, dept_id = ?, salary = ? WHERE emp_id = ? AND user_id = ?";
        Connection conn = DBConnection.getConnection();
        if (conn == null) return false;
        try {
            PreparedStatement ps = conn.prepareStatement(query);
            ps.setString(1, name);
            if (deptId > 0) {
                ps.setInt(2, deptId);
            } else {
                ps.setNull(2, Types.INTEGER);
            }
            ps.setDouble(3, salary);
            ps.setInt(4, empId);
            ps.setInt(5, userId);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.out.println("Error updating employee: " + e.getMessage());
            return false;
        }
    }

    public boolean deleteEmployee(int empId, int userId) {
        String query = "DELETE FROM employee WHERE emp_id = ? AND user_id = ?";
        Connection conn = DBConnection.getConnection();
        if (conn == null) return false;
        try {
            PreparedStatement ps = conn.prepareStatement(query);
            ps.setInt(1, empId);
            ps.setInt(2, userId);
            ps.executeUpdate();
            return true;
        } catch (SQLException e) {
            System.out.println("Error deleting employee: " + e.getMessage());
            return false;
        }
    }

    public List<Employee> searchByName(String name, int userId) {
        List<Employee> list = new ArrayList<>();
        String query = "SELECT * FROM employee WHERE emp_name LIKE ? AND user_id = ?";
        Connection conn = DBConnection.getConnection();
        if (conn == null) return list;
        try {
            PreparedStatement ps = conn.prepareStatement(query);
            ps.setString(1, "%" + name + "%");
            ps.setInt(2, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(new Employee(
                        rs.getInt("emp_id"),
                        rs.getString("emp_name"),
                        rs.getInt("dept_id"),
                        rs.getDouble("salary"),
                        rs.getString("join_date")
                ));
            }
        } catch (SQLException e) {
            System.out.println("Error searching employees: " + e.getMessage());
        }
        return list;
    }

    public List<Employee> filterByDepartment(int deptId, int userId) {
        List<Employee> list = new ArrayList<>();
        String query = "SELECT * FROM employee WHERE dept_id = ? AND user_id = ?";
        Connection conn = DBConnection.getConnection();
        if (conn == null) return list;
        try {
            PreparedStatement ps = conn.prepareStatement(query);
            ps.setInt(1, deptId);
            ps.setInt(2, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                list.add(new Employee(
                        rs.getInt("emp_id"),
                        rs.getString("emp_name"),
                        rs.getInt("dept_id"),
                        rs.getDouble("salary"),
                        rs.getString("join_date")
                ));
            }
        } catch (SQLException e) {
            System.out.println("Error filtering employees by department: " + e.getMessage());
        }
        return list;
    }

    public ResultSet getDepartmentReport(int userId) {
        String query = "SELECT d.dept_name, COUNT(e.emp_id) as total_employees, " +
                "AVG(e.salary) as avg_salary FROM department d " +
                "LEFT JOIN employee e ON d.dept_id = e.dept_id AND e.user_id = ? " +
                "WHERE d.user_id = ? " +
                "GROUP BY d.dept_name";
        Connection conn = DBConnection.getConnection();
        if (conn == null) return null;
        try {
            PreparedStatement ps = conn.prepareStatement(query);
            ps.setInt(1, userId);
            ps.setInt(2, userId);
            return ps.executeQuery();
        } catch (SQLException e) {
            System.out.println("Error generating department report: " + e.getMessage());
        }
        return null;
    }
}