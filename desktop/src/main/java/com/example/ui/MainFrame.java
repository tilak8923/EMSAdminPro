package com.example.ui;

import com.example.model.User;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class MainFrame extends JFrame {
    private User loggedInUser;

    public MainFrame(User user) {
        this.loggedInUser = user;

        setTitle("EMS Dashboard - " + user.getUsername());
        setSize(950, 680);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Set Window Icon
        java.net.URL imgURL = getClass().getResource("logo.png");
        if (imgURL != null) {
            setIconImage(new ImageIcon(imgURL).getImage());
        }

        JPanel mainContainer = new JPanel(new BorderLayout());

        // Header Panel (North)
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(UIManager.getColor("Panel.background"));
        headerPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, UIManager.getColor("Component.borderColor")),
                new EmptyBorder(12, 20, 12, 20)
        ));

        // Left Header: Brand Title
        JLabel brandLabel = new JLabel("Employee Management System");
        brandLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
        headerPanel.add(brandLabel, BorderLayout.WEST);

        // Right Header: User Details & Logout
        JPanel userPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        userPanel.setOpaque(false);

        // User info text
        JLabel userLabel = new JLabel("Active Session: " + user.getUsername());
        userLabel.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        // Role badge
        JLabel roleBadge = new JLabel(" " + user.getRole() + " ");
        roleBadge.setFont(new Font("Segoe UI", Font.BOLD, 10));
        roleBadge.setOpaque(true);
        if (user.getRole().equalsIgnoreCase("ADMIN")) {
            roleBadge.setBackground(new Color(220, 53, 69, 40)); // Red-ish tint for Admin
            roleBadge.setForeground(new Color(220, 53, 69));
        } else {
            roleBadge.setBackground(new Color(40, 167, 69, 40)); // Green-ish tint for standard user
            roleBadge.setForeground(new Color(40, 167, 69));
        }
        roleBadge.setBorder(BorderFactory.createLineBorder(roleBadge.getForeground(), 1, true));

        JButton logoutBtn = new JButton("Logout");
        logoutBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        logoutBtn.putClientProperty("JButton.buttonType", "outlined");
        logoutBtn.addActionListener(e -> {
            int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to logout?", "Confirm Logout", JOptionPane.YES_NO_OPTION);
            if (confirm == JOptionPane.YES_OPTION) {
                dispose();
                new LoginFrame();
            }
        });

        userPanel.add(userLabel);
        userPanel.add(roleBadge);
        userPanel.add(logoutBtn);
        headerPanel.add(userPanel, BorderLayout.EAST);

        // Tabbed Pane (Center)
        JTabbedPane tabbedPane = new JTabbedPane();
        tabbedPane.setFont(new Font("Segoe UI", Font.BOLD, 13));
        tabbedPane.putClientProperty("JTabbedPane.showTabSeparators", true);
        tabbedPane.putClientProperty("JTabbedPane.tabHeight", 38);
        tabbedPane.putClientProperty("JTabbedPane.tabInsets", new Insets(0, 20, 0, 20));

        tabbedPane.addTab("Employees", new EmployeePanel(loggedInUser));
        tabbedPane.addTab("Departments", new DepartmentPanel(loggedInUser));
        tabbedPane.addTab("Reports", new ReportPanel(loggedInUser));

        mainContainer.add(headerPanel, BorderLayout.NORTH);
        mainContainer.add(tabbedPane, BorderLayout.CENTER);

        add(mainContainer);
    }
}