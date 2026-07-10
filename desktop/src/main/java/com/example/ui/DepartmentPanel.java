package com.example.ui;

import com.example.dao.DepartmentDAO;
import com.example.model.Department;
import com.example.model.User;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class DepartmentPanel extends JPanel {
    private DepartmentDAO deptDAO = new DepartmentDAO();
    private JTable table;
    private DefaultTableModel tableModel;
    private User loggedInUser;

    public DepartmentPanel(User user) {
        this.loggedInUser = user;
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(15, 15, 15, 15));

        // JTable Configuration
        tableModel = new DefaultTableModel(new String[]{"ID", "Department Name"}, 0) {
            public boolean isCellEditable(int row, int column) { return false; }
        };
        table = new JTable(tableModel);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setRowHeight(28);
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(true);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        table.getTableHeader().setReorderingAllowed(false);

        // Center ID Column alignment
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        table.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);

        JScrollPane scrollPane = new JScrollPane(table);
        add(scrollPane, BorderLayout.CENTER);

        // Bottom Button Actions Bar
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        btnPanel.setBorder(new EmptyBorder(10, 0, 0, 0));

        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        btnPanel.add(refreshBtn);

        if (loggedInUser.getRole().equals("ADMIN")) {
            JButton addBtn = new JButton("Add Department");
            addBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
            addBtn.putClientProperty("JButton.buttonType", "default");

            JButton updateBtn = new JButton("Edit");
            updateBtn.setFont(new Font("Segoe UI", Font.PLAIN, 12));

            JButton deleteBtn = new JButton("Delete");
            deleteBtn.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            deleteBtn.setForeground(new Color(220, 53, 69));

            btnPanel.add(addBtn);
            btnPanel.add(updateBtn);
            btnPanel.add(deleteBtn);

            addBtn.addActionListener(e -> showDepartmentDialog(null));
            updateBtn.addActionListener(e -> {
                int selectedRow = table.getSelectedRow();
                if (selectedRow == -1) {
                    JOptionPane.showMessageDialog(this, "Please select a department to edit!", "Warning", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                int deptId = (int) tableModel.getValueAt(selectedRow, 0);
                String name = (String) tableModel.getValueAt(selectedRow, 1);
                showDepartmentDialog(new Department(deptId, name));
            });
            deleteBtn.addActionListener(e -> {
                int selectedRow = table.getSelectedRow();
                if (selectedRow == -1) {
                    JOptionPane.showMessageDialog(this, "Please select a department to delete!", "Warning", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                int deptId = (int) tableModel.getValueAt(selectedRow, 0);
                String name = (String) tableModel.getValueAt(selectedRow, 1);
                int confirm = JOptionPane.showConfirmDialog(this,
                        "Are you sure you want to delete department: " + name + "?\nDeleting this will unassign its employees.",
                        "Confirm Deletion", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
                if (confirm == JOptionPane.YES_OPTION) {
                    if (deptDAO.deleteDepartment(deptId, loggedInUser.getUserId())) {
                        JOptionPane.showMessageDialog(this, "Department deleted successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
                        loadDepartments();
                    } else {
                        JOptionPane.showMessageDialog(this, "Failed to delete department.", "Error", JOptionPane.ERROR_MESSAGE);
                    }
                }
            });
        }
        add(btnPanel, BorderLayout.SOUTH);

        loadDepartments();
        refreshBtn.addActionListener(e -> loadDepartments());
    }

    private void loadDepartments() {
        tableModel.setRowCount(0);
        List<Department> list = deptDAO.getAllDepartments(loggedInUser.getUserId());
        for (Department d : list) {
            tableModel.addRow(new Object[]{d.getDeptId(), d.getDeptName()});
        }
    }

    private void showDepartmentDialog(Department dept) {
        Window parentWindow = SwingUtilities.getWindowAncestor(this);
        JDialog dialog = new JDialog(parentWindow, dept == null ? "Add Department" : "Edit Department", Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setSize(380, 180);
        dialog.setLocationRelativeTo(parentWindow);
        dialog.setResizable(false);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(new EmptyBorder(15, 15, 15, 15));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 5, 8, 5);

        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.3;
        JLabel nameLabel = new JLabel("Department Name:");
        nameLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        panel.add(nameLabel, gbc);

        gbc.gridx = 1; gbc.weightx = 0.7;
        JTextField nameField = new JTextField(15);
        nameField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        if (dept != null) nameField.setText(dept.getDeptName());
        panel.add(nameField, gbc);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        JButton saveBtn = new JButton(dept == null ? "Add" : "Save Changes");
        saveBtn.putClientProperty("JButton.buttonType", "default");
        JButton cancelBtn = new JButton("Cancel");

        btnPanel.add(saveBtn);
        btnPanel.add(cancelBtn);

        gbc.gridx = 0; gbc.gridy = 1; gbc.gridwidth = 2;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(15, 5, 0, 5);
        panel.add(btnPanel, gbc);

        cancelBtn.addActionListener(e -> dialog.dispose());
        saveBtn.addActionListener(e -> {
            String name = nameField.getText().trim();
            if (name.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Department name cannot be empty!", "Validation Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            boolean success;
            if (dept == null) {
                success = deptDAO.addDepartment(name, loggedInUser.getUserId());
            } else {
                success = deptDAO.updateDepartment(dept.getDeptId(), name, loggedInUser.getUserId());
            }

            if (success) {
                JOptionPane.showMessageDialog(dialog, dept == null ? "Department added!" : "Department updated!", "Success", JOptionPane.INFORMATION_MESSAGE);
                dialog.dispose();
                loadDepartments();
            } else {
                JOptionPane.showMessageDialog(dialog, "Operation failed. Department may already exist or database error.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        dialog.add(panel);
        dialog.setVisible(true);
    }
}