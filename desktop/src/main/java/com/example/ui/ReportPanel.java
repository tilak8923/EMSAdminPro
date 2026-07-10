package com.example.ui;

import com.example.dao.EmployeeDAO;
import com.example.model.User;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.ResultSet;
import java.sql.SQLException;

public class ReportPanel extends JPanel {
    private EmployeeDAO empDAO = new EmployeeDAO();
    private User loggedInUser;
    private JTable table;
    private DefaultTableModel tableModel;
    private JLabel totalEmpLabel;
    private JLabel avgSalaryLabel;
    private JLabel totalDeptsLabel;

    public ReportPanel(User user) {
        this.loggedInUser = user;
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(15, 15, 15, 15));

        // Title and KPI Section Panel (North)
        JPanel northPanel = new JPanel(new BorderLayout());
        northPanel.setBorder(new EmptyBorder(0, 0, 15, 0));

        JLabel titleLabel = new JLabel("Department Analytics Dashboard");
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 16));
        titleLabel.setBorder(new EmptyBorder(0, 0, 12, 0));
        northPanel.add(titleLabel, BorderLayout.NORTH);

        // KPI Panel holding three summary cards
        JPanel kpiPanel = new JPanel(new GridLayout(1, 3, 15, 0));
        kpiPanel.setOpaque(false);

        // Card 1: Total Employees
        JPanel card1 = createKPICard("Total Employees", totalEmpLabel = new JLabel("0", SwingConstants.CENTER));
        // Card 2: Average Salary
        JPanel card2 = createKPICard("Average Salary", avgSalaryLabel = new JLabel("$0.00", SwingConstants.CENTER));
        // Card 3: Active Departments
        JPanel card3 = createKPICard("Active Departments", totalDeptsLabel = new JLabel("0", SwingConstants.CENTER));

        kpiPanel.add(card1);
        kpiPanel.add(card2);
        kpiPanel.add(card3);
        northPanel.add(kpiPanel, BorderLayout.CENTER);
        add(northPanel, BorderLayout.NORTH);

        // JTable Configuration (Center)
        tableModel = new DefaultTableModel(new String[]{"Department Name", "Total Employees", "Average Salary"}, 0) {
            public boolean isCellEditable(int row, int column) { return false; }
        };
        table = new JTable(tableModel);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setRowHeight(28);
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(true);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        table.getTableHeader().setReorderingAllowed(false);

        // Center align the numeric/text columns
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        table.getColumnModel().getColumn(1).setCellRenderer(centerRenderer);
        table.getColumnModel().getColumn(2).setCellRenderer(centerRenderer);

        JScrollPane scrollPane = new JScrollPane(table);
        add(scrollPane, BorderLayout.CENTER);

        // Actions Panel (South)
        JPanel southPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        southPanel.setBorder(new EmptyBorder(10, 0, 0, 0));

        JButton refreshBtn = new JButton("Reload Analytics");
        refreshBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        refreshBtn.addActionListener(e -> loadReport());
        southPanel.add(refreshBtn);
        add(southPanel, BorderLayout.SOUTH);

        // Core Load Action
        loadReport();
    }

    private JPanel createKPICard(String title, JLabel valueLabel) {
        JPanel card = new JPanel(new BorderLayout());
        card.setBackground(UIManager.getColor("Panel.background"));
        card.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(UIManager.getColor("Component.borderColor"), 1, true),
                new EmptyBorder(12, 12, 12, 12)
        ));

        JLabel titleLabel = new JLabel(title, SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        titleLabel.setForeground(Color.GRAY);

        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        valueLabel.setForeground(UIManager.getColor("Button.focusedBorderColor"));

        card.add(titleLabel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }

    private void loadReport() {
        tableModel.setRowCount(0);
        ResultSet rs = empDAO.getDepartmentReport(loggedInUser.getUserId());
        if (rs == null) return;

        int totalEmployees = 0;
        double sumSalary = 0;
        int activeDepts = 0;

        try {
            while (rs.next()) {
                String deptName = rs.getString("dept_name");
                int total = rs.getInt("total_employees");
                double avgSalary = rs.getDouble("avg_salary");

                tableModel.addRow(new Object[]{
                        deptName != null ? deptName : "Unassigned",
                        total,
                        "$" + String.format("%.2f", avgSalary)
                });

                totalEmployees += total;
                sumSalary += (avgSalary * total);
                activeDepts++;
            }

            // Update KPI cards
            totalEmpLabel.setText(String.valueOf(totalEmployees));
            totalDeptsLabel.setText(String.valueOf(activeDepts));
            if (totalEmployees > 0) {
                avgSalaryLabel.setText("$" + String.format("%.2f", (sumSalary / totalEmployees)));
            } else {
                avgSalaryLabel.setText("$0.00");
            }

        } catch (SQLException e) {
            JOptionPane.showMessageDialog(this, "Error loading report: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
        } finally {
            try {
                // Ensure statement and connection are freed if needed, but since it's shared, just let it close
                rs.getStatement().close();
            } catch (Exception ex) {
                // Ignore
            }
        }
    }
}