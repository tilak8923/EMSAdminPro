package com.example.ui;

import com.example.dao.DepartmentDAO;
import com.example.dao.EmployeeDAO;
import com.example.model.Department;
import com.example.model.Employee;
import com.example.model.User;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;
import java.util.List;

public class EmployeePanel extends JPanel {
    private EmployeeDAO empDAO = new EmployeeDAO();
    private DepartmentDAO deptDAO = new DepartmentDAO();
    private JTable table;
    private DefaultTableModel tableModel;
    private User loggedInUser;
    private JTextField searchField;
    private JComboBox<Department> deptCombo;
    private JLabel pageLabel;
    private int currentPage = 0;
    private final int PAGE_SIZE = 12;
    private List<Employee> currentList;

    public EmployeePanel(User user) {
        this.loggedInUser = user;
        setLayout(new BorderLayout());
        setBorder(new EmptyBorder(15, 15, 15, 15));

        // Top Search & Filter Bar
        JPanel topBar = new JPanel(new BorderLayout());
        topBar.setBorder(new EmptyBorder(0, 0, 10, 0));

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        searchField = new JTextField(18);
        searchField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        searchField.putClientProperty("JTextField.placeholderText", "Search by name...");
        searchField.putClientProperty("JTextField.showClearButton", true);

        JButton searchBtn = new JButton("Search");
        searchBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        JButton showAllBtn = new JButton("Reset");
        showAllBtn.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        showAllBtn.putClientProperty("JButton.buttonType", "outlined");

        searchPanel.add(searchField);
        searchPanel.add(searchBtn);
        searchPanel.add(showAllBtn);

        JPanel filterPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        filterPanel.add(new JLabel("Department:"));
        deptCombo = new JComboBox<>();
        deptCombo.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        loadDepartmentFilter();

        filterPanel.add(deptCombo);

        topBar.add(searchPanel, BorderLayout.WEST);
        topBar.add(filterPanel, BorderLayout.EAST);
        add(topBar, BorderLayout.NORTH);

        // Data Table Configuration
        tableModel = new DefaultTableModel(new String[]{"ID", "Full Name", "Department ID", "Salary", "Join Date"}, 0) {
            public boolean isCellEditable(int row, int column) { return false; }
        };
        table = new JTable(tableModel);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        table.setRowHeight(28);
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(true);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 13));
        table.getTableHeader().setReorderingAllowed(false);

        // Format JTable Cell Alignments
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        table.getColumnModel().getColumn(0).setCellRenderer(centerRenderer);
        table.getColumnModel().getColumn(2).setCellRenderer(centerRenderer);
        table.getColumnModel().getColumn(4).setCellRenderer(centerRenderer);

        JScrollPane scrollPane = new JScrollPane(table);
        add(scrollPane, BorderLayout.CENTER);

        // Bottom Dashboard Action Bar
        JPanel bottomBar = new JPanel(new BorderLayout());
        bottomBar.setBorder(new EmptyBorder(10, 0, 0, 0));

        JPanel actionsPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        JButton refreshBtn = new JButton("Refresh");
        refreshBtn.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        JButton exportBtn = new JButton("Export CSV");
        exportBtn.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        exportBtn.putClientProperty("JButton.buttonType", "outlined");

        actionsPanel.add(refreshBtn);
        actionsPanel.add(exportBtn);

        if (loggedInUser.getRole().equals("ADMIN")) {
            JButton addBtn = new JButton("Add Employee");
            addBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
            addBtn.putClientProperty("JButton.buttonType", "default");

            JButton updateBtn = new JButton("Edit");
            updateBtn.setFont(new Font("Segoe UI", Font.PLAIN, 12));

            JButton deleteBtn = new JButton("Delete");
            deleteBtn.setFont(new Font("Segoe UI", Font.PLAIN, 12));
            deleteBtn.setForeground(new Color(220, 53, 69));

            actionsPanel.add(addBtn);
            actionsPanel.add(updateBtn);
            actionsPanel.add(deleteBtn);

            addBtn.addActionListener(e -> showEmployeeDialog(null));
            updateBtn.addActionListener(e -> {
                int selectedRow = table.getSelectedRow();
                if (selectedRow == -1) {
                    JOptionPane.showMessageDialog(this, "Please select an employee to edit!", "Warning", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                int empId = (int) tableModel.getValueAt(selectedRow, 0);
                Employee emp = empDAO.getEmployeeById(empId, loggedInUser.getUserId());
                if (emp != null) {
                    showEmployeeDialog(emp);
                }
            });
            deleteBtn.addActionListener(e -> {
                int selectedRow = table.getSelectedRow();
                if (selectedRow == -1) {
                    JOptionPane.showMessageDialog(this, "Please select an employee to delete!", "Warning", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                int empId = (int) tableModel.getValueAt(selectedRow, 0);
                String empName = (String) tableModel.getValueAt(selectedRow, 1);
                int confirm = JOptionPane.showConfirmDialog(this,
                        "Are you sure you want to delete employee: " + empName + "?",
                        "Confirm Deletion", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
                if (confirm == JOptionPane.YES_OPTION) {
                    if (empDAO.deleteEmployee(empId, loggedInUser.getUserId())) {
                        JOptionPane.showMessageDialog(this, "Employee deleted successfully.", "Success", JOptionPane.INFORMATION_MESSAGE);
                        loadEmployees();
                    } else {
                        JOptionPane.showMessageDialog(this, "Failed to delete employee.", "Error", JOptionPane.ERROR_MESSAGE);
                    }
                }
            });
        }

        JPanel paginationPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        JButton prevBtn = new JButton("< Prev");
        prevBtn.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        pageLabel = new JLabel("Page 1");
        pageLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
        JButton nextBtn = new JButton("Next >");
        nextBtn.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        paginationPanel.add(prevBtn);
        paginationPanel.add(pageLabel);
        paginationPanel.add(nextBtn);

        bottomBar.add(actionsPanel, BorderLayout.WEST);
        bottomBar.add(paginationPanel, BorderLayout.EAST);
        add(bottomBar, BorderLayout.SOUTH);

        // Core Load Action
        loadEmployees();

        // Listeners
        searchBtn.addActionListener(e -> {
            String name = searchField.getText().trim();
            if (!name.isEmpty()) {
                currentList = empDAO.searchByName(name, loggedInUser.getUserId());
                currentPage = 0;
                displayPage();
            }
        });
        searchField.addActionListener(searchBtn.getActionListeners()[0]);
        showAllBtn.addActionListener(e -> {
            searchField.setText("");
            deptCombo.setSelectedIndex(0);
            loadEmployees();
        });
        deptCombo.addActionListener(e -> {
            if (deptCombo.getSelectedIndex() < 0) return;
            Department selected = (Department) deptCombo.getSelectedItem();
            if (selected.getDeptId() == 0) {
                loadEmployees();
            } else {
                currentList = empDAO.filterByDepartment(selected.getDeptId(), loggedInUser.getUserId());
                currentPage = 0;
                displayPage();
            }
        });
        refreshBtn.addActionListener(e -> {
            loadDepartmentFilter();
            loadEmployees();
        });
        prevBtn.addActionListener(e -> {
            if (currentPage > 0) {
                currentPage--;
                displayPage();
            }
        });
        nextBtn.addActionListener(e -> {
            if ((currentPage + 1) * PAGE_SIZE < currentList.size()) {
                currentPage++;
                displayPage();
            }
        });
        exportBtn.addActionListener(e -> exportToCSV());
    }

    private void loadDepartmentFilter() {
        deptCombo.removeAllItems();
        deptCombo.addItem(new Department(0, "All Departments"));
        for (Department d : deptDAO.getAllDepartments(loggedInUser.getUserId())) {
            deptCombo.addItem(d);
        }
    }

    private void loadEmployees() {
        currentList = empDAO.getAllEmployees(loggedInUser.getUserId());
        currentPage = 0;
        displayPage();
    }

    private void displayPage() {
        tableModel.setRowCount(0);
        int start = currentPage * PAGE_SIZE;
        int end = Math.min(start + PAGE_SIZE, currentList.size());
        for (int i = start; i < end; i++) {
            Employee emp = currentList.get(i);
            tableModel.addRow(new Object[]{
                    emp.getEmpId(), emp.getEmpName(),
                    emp.getDeptId(), emp.getSalary(), emp.getJoinDate()
            });
        }
        pageLabel.setText("Page " + (currentPage + 1));
    }

    private void exportToCSV() {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setSelectedFile(new java.io.File("employees.csv"));
        int result = fileChooser.showSaveDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            try (FileWriter fw = new FileWriter(fileChooser.getSelectedFile())) {
                fw.write("ID,Name,Dept ID,Salary,Join Date\n");
                for (Employee emp : currentList) {
                    fw.write(emp.getEmpId() + "," + emp.getEmpName() + "," +
                            emp.getDeptId() + "," + emp.getSalary() + "," +
                            emp.getJoinDate() + "\n");
                }
                JOptionPane.showMessageDialog(this, "Data exported successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
            } catch (IOException ex) {
                JOptionPane.showMessageDialog(this, "Export failed: " + ex.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    private void showEmployeeDialog(Employee emp) {
        Window parentWindow = SwingUtilities.getWindowAncestor(this);
        JDialog dialog = new JDialog(parentWindow, emp == null ? "Add Employee" : "Edit Employee", Dialog.ModalityType.APPLICATION_MODAL);
        dialog.setSize(400, 320);
        dialog.setLocationRelativeTo(parentWindow);
        dialog.setResizable(false);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 5, 8, 5);

        // Name
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.3;
        panel.add(new JLabel("Full Name:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.7;
        JTextField nameField = new JTextField(15);
        if (emp != null) nameField.setText(emp.getEmpName());
        panel.add(nameField, gbc);

        // Department
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.3;
        panel.add(new JLabel("Department:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.7;
        JComboBox<Department> dialogDeptCombo = new JComboBox<>();
        List<Department> depts = deptDAO.getAllDepartments(loggedInUser.getUserId());
        for (Department d : depts) {
            dialogDeptCombo.addItem(d);
            if (emp != null && emp.getDeptId() == d.getDeptId()) {
                dialogDeptCombo.setSelectedItem(d);
            }
        }
        panel.add(dialogDeptCombo, gbc);

        // Salary
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0.3;
        panel.add(new JLabel("Salary:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.7;
        JTextField salaryField = new JTextField(15);
        if (emp != null) salaryField.setText(String.valueOf(emp.getSalary()));
        panel.add(salaryField, gbc);

        // Join Date
        gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0.3;
        panel.add(new JLabel("Join Date:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.7;
        JTextField dateField = new JTextField(15);
        dateField.putClientProperty("JTextField.placeholderText", "YYYY-MM-DD");
        if (emp != null) {
            dateField.setText(emp.getJoinDate());
        } else {
            dateField.setText(LocalDate.now().toString());
        }
        panel.add(dateField, gbc);

        // Actions
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        JButton saveBtn = new JButton(emp == null ? "Add" : "Save Changes");
        saveBtn.putClientProperty("JButton.buttonType", "default");
        JButton cancelBtn = new JButton("Cancel");

        btnPanel.add(saveBtn);
        btnPanel.add(cancelBtn);

        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(15, 5, 0, 5);
        panel.add(btnPanel, gbc);

        cancelBtn.addActionListener(e -> dialog.dispose());
        saveBtn.addActionListener(e -> {
            String name = nameField.getText().trim();
            String salaryStr = salaryField.getText().trim();
            String dateStr = dateField.getText().trim();
            Department selectedDept = (Department) dialogDeptCombo.getSelectedItem();

            if (name.isEmpty()) {
                JOptionPane.showMessageDialog(dialog, "Employee name is required!", "Validation Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            double salary;
            try {
                salary = Double.parseDouble(salaryStr);
                if (salary < 0) throw new NumberFormatException();
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(dialog, "Salary must be a valid positive number!", "Validation Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            try {
                LocalDate.parse(dateStr);
            } catch (DateTimeParseException ex) {
                JOptionPane.showMessageDialog(dialog, "Join date must be in YYYY-MM-DD format!", "Validation Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            int deptId = selectedDept != null ? selectedDept.getDeptId() : 0;

            boolean success;
            if (emp == null) {
                success = empDAO.addEmployee(name, deptId, salary, dateStr, loggedInUser.getUserId());
            } else {
                success = empDAO.updateEmployee(emp.getEmpId(), name, deptId, salary, loggedInUser.getUserId());
            }

            if (success) {
                JOptionPane.showMessageDialog(dialog, emp == null ? "Employee added!" : "Employee updated!", "Success", JOptionPane.INFORMATION_MESSAGE);
                dialog.dispose();
                loadEmployees();
            } else {
                JOptionPane.showMessageDialog(dialog, "Operation failed. Database error.", "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        dialog.add(panel);
        dialog.setVisible(true);
    }
}