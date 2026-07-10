package com.example.ui;

import com.example.dao.UserDAO;
import com.example.model.User;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;

public class LoginFrame extends JFrame {
    private JTextField usernameField;
    private JPasswordField passwordField;
    private UserDAO userDAO = new UserDAO();

    public LoginFrame() {
        setTitle("Employee Management System - Login");
        setSize(420, 350);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        // Set Window Icon
        java.net.URL imgURL = getClass().getResource("/logo.png");
        if (imgURL != null) {
            setIconImage(new ImageIcon(imgURL).getImage());
        }

        // Main background panel
        JPanel mainPanel = new JPanel(new BorderLayout());
        mainPanel.setBorder(new EmptyBorder(25, 25, 25, 25));

        // Header Title
        JPanel headerPanel = new JPanel(new GridLayout(2, 1, 5, 5));
        JLabel titleLabel = new JLabel("EMS Portal", SwingConstants.CENTER);
        titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        JLabel subLabel = new JLabel("Log in or register to manage records", SwingConstants.CENTER);
        subLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        subLabel.setForeground(Color.GRAY);
        headerPanel.add(titleLabel);
        headerPanel.add(subLabel);
        mainPanel.add(headerPanel, BorderLayout.NORTH);

        // Form Fields Container
        JPanel formPanel = new JPanel(new GridBagLayout());
        formPanel.setBorder(new EmptyBorder(15, 0, 15, 0));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 0, 8, 0);
        gbc.weightx = 1.0;

        // Username Field
        gbc.gridx = 0; gbc.gridy = 0;
        usernameField = new JTextField(15);
        usernameField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        usernameField.putClientProperty("JTextField.placeholderText", "Username");
        usernameField.putClientProperty("JTextField.showClearButton", true);
        formPanel.add(usernameField, gbc);

        // Password Field
        gbc.gridx = 0; gbc.gridy = 1;
        passwordField = new JPasswordField(15);
        passwordField.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        passwordField.putClientProperty("JTextField.placeholderText", "Password");
        passwordField.putClientProperty("JPasswordField.showRevealButton", true);
        formPanel.add(passwordField, gbc);

        mainPanel.add(formPanel, BorderLayout.CENTER);

        // Footer Actions Panel (Grid layout for multiple actions)
        JPanel footerPanel = new JPanel(new GridBagLayout());
        GridBagConstraints fGbc = new GridBagConstraints();
        fGbc.fill = GridBagConstraints.HORIZONTAL;
        fGbc.insets = new Insets(5, 0, 5, 0);
        fGbc.weightx = 1.0;

        JButton loginBtn = new JButton("Log In");
        loginBtn.setFont(new Font("Segoe UI", Font.BOLD, 13));
        loginBtn.putClientProperty("JButton.buttonType", "default"); // primary color styling

        JButton registerBtn = new JButton("Create New Account");
        registerBtn.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        registerBtn.putClientProperty("JButton.buttonType", "outlined"); // styled outline

        JButton dbSettingsBtn = new JButton("Database Connection Settings");
        dbSettingsBtn.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        dbSettingsBtn.putClientProperty("JButton.buttonType", "outlined"); 

        fGbc.gridx = 0; fGbc.gridy = 0;
        footerPanel.add(loginBtn, fGbc);

        fGbc.gridy = 1;
        footerPanel.add(registerBtn, fGbc);

        fGbc.gridy = 2;
        fGbc.insets = new Insets(10, 0, 0, 0);
        footerPanel.add(dbSettingsBtn, fGbc);

        mainPanel.add(footerPanel, BorderLayout.SOUTH);

        // Action Listeners
        loginBtn.addActionListener(e -> {
            String username = usernameField.getText().trim();
            String password = new String(passwordField.getPassword());

            if (username.isEmpty() || password.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please enter your username and password!", "Missing Info", JOptionPane.WARNING_MESSAGE);
                return;
            }

            // Run DB query in a separate thread so UI does not stutter
            new Thread(() -> {
                User user = userDAO.login(username, password);
                SwingUtilities.invokeLater(() -> {
                    if (user != null) {
                        JOptionPane.showMessageDialog(this, "Welcome back, " + user.getUsername() + "!", "Login Success", JOptionPane.INFORMATION_MESSAGE);
                        dispose();
                        MainFrame mainFrame = new MainFrame(user);
                        mainFrame.setVisible(true);
                    } else {
                        JOptionPane.showMessageDialog(this, "Invalid username or password. Please try again.", "Authentication Failed", JOptionPane.ERROR_MESSAGE);
                    }
                });
            }).start();
        });

        registerBtn.addActionListener(e -> showRegisterDialog());

        dbSettingsBtn.addActionListener(e -> {
            dispose();
            new DBConnectionFrame();
        });

        // Trigger Login on Enter press
        passwordField.addActionListener(e -> loginBtn.doClick());

        add(mainPanel);
        setVisible(true);
    }

    private void showRegisterDialog() {
        JDialog registerDialog = new JDialog(this, "Create New Account", Dialog.ModalityType.APPLICATION_MODAL);
        registerDialog.setSize(380, 320);
        registerDialog.setLocationRelativeTo(this);
        registerDialog.setResizable(false);

        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(new EmptyBorder(20, 20, 20, 20));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(8, 5, 8, 5);

        // Username
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.3;
        panel.add(new JLabel("Username:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.7;
        JTextField regUserField = new JTextField(15);
        panel.add(regUserField, gbc);

        // Password
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.3;
        panel.add(new JLabel("Password:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.7;
        JPasswordField regPassField = new JPasswordField(15);
        panel.add(regPassField, gbc);

        // Confirm Password
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0.3;
        panel.add(new JLabel("Confirm Pass:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.7;
        JPasswordField regConfirmField = new JPasswordField(15);
        panel.add(regConfirmField, gbc);

        // Role
        gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0.3;
        panel.add(new JLabel("Account Role:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.7;
        JComboBox<String> roleCombo = new JComboBox<>(new String[]{"ADMIN", "USER"});
        panel.add(roleCombo, gbc);

        // Actions Buttons
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        JButton saveBtn = new JButton("Register");
        saveBtn.putClientProperty("JButton.buttonType", "default");
        JButton cancelBtn = new JButton("Cancel");
        btnPanel.add(saveBtn);
        btnPanel.add(cancelBtn);

        gbc.gridx = 0; gbc.gridy = 4; gbc.gridwidth = 2;
        gbc.weightx = 1.0;
        gbc.insets = new Insets(15, 5, 0, 5);
        panel.add(btnPanel, gbc);

        cancelBtn.addActionListener(e -> registerDialog.dispose());
        saveBtn.addActionListener(e -> {
            String user = regUserField.getText().trim();
            String pass = new String(regPassField.getPassword());
            String confirm = new String(regConfirmField.getPassword());
            String role = (String) roleCombo.getSelectedItem();

            if (user.isEmpty() || pass.isEmpty()) {
                JOptionPane.showMessageDialog(registerDialog, "Username and password fields are required!", "Validation Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            if (!pass.equals(confirm)) {
                JOptionPane.showMessageDialog(registerDialog, "Passwords do not match!", "Validation Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            new Thread(() -> {
                boolean success = userDAO.register(user, pass, role);
                SwingUtilities.invokeLater(() -> {
                    if (success) {
                        JOptionPane.showMessageDialog(this, "Account created successfully! You can now log in.", "Registration Success", JOptionPane.INFORMATION_MESSAGE);
                        registerDialog.dispose();
                    } else {
                        JOptionPane.showMessageDialog(registerDialog, "Registration failed. Username may already exist or connection failed.", "Error", JOptionPane.ERROR_MESSAGE);
                    }
                });
            }).start();
        });

        registerDialog.add(panel);
        registerDialog.setVisible(true);
    }
}