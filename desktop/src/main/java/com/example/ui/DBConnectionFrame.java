package com.example.ui;

import com.example.db.DBConnection;
import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.net.URI;

public class DBConnectionFrame extends JFrame {
    private CardLayout cardLayout;
    private JPanel cardsPanel;
    private int currentStep = 1;

    // Sidebar indicators
    private JLabel step1Indicator;
    private JLabel step2Indicator;

    // Navigation buttons
    private JButton backBtn;
    private JButton nextBtn;
    private JButton finishBtn;

    // Step 1 variables
    private JRadioButton pgRadio;
    private JRadioButton mysqlRadio;
    private JButton openConsoleBtn;

    // Step 2 variables
    private JTextField hostField;
    private JTextField portField;
    private JTextField dbNameField;
    private JTextField userField;
    private JPasswordField passField;
    private JLabel statusLabel;
    private JButton testConnectionBtn;

    public DBConnectionFrame() {
        setTitle("EMS Admin Pro - Production Setup Wizard");
        setSize(850, 500);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setResizable(false);

        // Set Window Icon
        java.net.URL imgURL = getClass().getResource("/logo.png");
        if (imgURL != null) {
            setIconImage(new ImageIcon(imgURL).getImage());
        }

        JPanel mainPanel = new JPanel(new BorderLayout());

        // Left Sidebar panel (Steps tracker)
        JPanel sidebarPanel = new JPanel(new GridLayout(6, 1, 10, 10));
        sidebarPanel.setBackground(UIManager.getColor("Panel.background").darker());
        sidebarPanel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 0, 1, UIManager.getColor("Component.borderColor")),
                new EmptyBorder(30, 20, 30, 20)
        ));
        sidebarPanel.setPreferredSize(new Dimension(240, 500));

        JLabel wizardTitle = new JLabel("Wizard Setup", SwingConstants.LEFT);
        wizardTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        sidebarPanel.add(wizardTitle);

        step1Indicator = new JLabel("1. Database Choice", SwingConstants.LEFT);
        step1Indicator.setFont(new Font("Segoe UI", Font.BOLD, 14));
        sidebarPanel.add(step1Indicator);

        step2Indicator = new JLabel("2. Database Settings", SwingConstants.LEFT);
        step2Indicator.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        step2Indicator.setForeground(Color.GRAY);
        sidebarPanel.add(step2Indicator);

        // Add fillers
        sidebarPanel.add(new JLabel(""));
        sidebarPanel.add(new JLabel(""));
        sidebarPanel.add(new JLabel(""));

        mainPanel.add(sidebarPanel, BorderLayout.WEST);

        // Center panel (Cards container)
        cardLayout = new CardLayout();
        cardsPanel = new JPanel(cardLayout);
        cardsPanel.setBorder(new EmptyBorder(25, 35, 25, 35));

        createStep1Card();
        createStep2Card();

        mainPanel.add(cardsPanel, BorderLayout.CENTER);

        // Bottom Navigation Bar
        JPanel navBar = new JPanel(new BorderLayout());
        navBar.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createMatteBorder(1, 0, 0, 0, UIManager.getColor("Component.borderColor")),
                new EmptyBorder(15, 20, 15, 20)
        ));

        JPanel navBtnGrid = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        backBtn = new JButton("< Back");
        backBtn.setEnabled(false);
        nextBtn = new JButton("Next >");
        finishBtn = new JButton("Finish Setup");
        finishBtn.setEnabled(false);
        finishBtn.putClientProperty("JButton.buttonType", "default");

        navBtnGrid.add(backBtn);
        navBtnGrid.add(nextBtn);
        navBtnGrid.add(finishBtn);
        navBar.add(navBtnGrid, BorderLayout.EAST);

        JButton cancelBtn = new JButton("Cancel");
        navBar.add(cancelBtn, BorderLayout.WEST);

        mainPanel.add(navBar, BorderLayout.SOUTH);

        // Action Listeners for Navigation
        backBtn.addActionListener(e -> navigateSteps(-1));
        nextBtn.addActionListener(e -> navigateSteps(1));
        finishBtn.addActionListener(e -> saveAndLaunch());
        cancelBtn.addActionListener(e -> System.exit(0));

        add(mainPanel);
        setVisible(true);
    }

    private void createStep1Card() {
        JPanel step1Panel = new JPanel(new BorderLayout());

        JPanel titlePanel = new JPanel(new GridLayout(2, 1, 5, 5));
        JLabel header = new JLabel("Step 1: Choose Database & Platform");
        header.setFont(new Font("Segoe UI", Font.BOLD, 22));
        JLabel desc = new JLabel("Select your SQL database engine and open a free service provider console.");
        desc.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        desc.setForeground(Color.GRAY);
        titlePanel.add(header);
        titlePanel.add(desc);
        step1Panel.add(titlePanel, BorderLayout.NORTH);

        JPanel bodyPanel = new JPanel(new GridBagLayout());
        bodyPanel.setBorder(new EmptyBorder(25, 0, 0, 0));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(10, 0, 10, 0);
        gbc.weightx = 1.0;

        // Choose database radio
        gbc.gridx = 0; gbc.gridy = 0;
        JLabel chooseLabel = new JLabel("Choose Database Engine:");
        chooseLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        bodyPanel.add(chooseLabel, gbc);

        gbc.gridy = 1;
        JPanel radioPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 20, 0));
        pgRadio = new JRadioButton("PostgreSQL (e.g. Neon or Aiven)", true);
        pgRadio.setFont(new Font("Segoe UI", Font.BOLD, 12));
        mysqlRadio = new JRadioButton("MySQL (e.g. Aiven)");
        mysqlRadio.setFont(new Font("Segoe UI", Font.BOLD, 12));
        ButtonGroup dbGroup = new ButtonGroup();
        dbGroup.add(pgRadio);
        dbGroup.add(mysqlRadio);
        radioPanel.add(pgRadio);
        radioPanel.add(mysqlRadio);
        bodyPanel.add(radioPanel, gbc);

        // Step by step guides
        gbc.gridy = 2;
        gbc.insets = new Insets(20, 0, 5, 0);
        JLabel guideLabel = new JLabel("Step-by-Step Hosting Guide:");
        guideLabel.setFont(new Font("Segoe UI", Font.BOLD, 14));
        bodyPanel.add(guideLabel, gbc);

        gbc.gridy = 3;
        gbc.insets = new Insets(5, 5, 5, 5);
        JTextPane guideText = new JTextPane();
        guideText.setContentType("text/html");
        guideText.setText("<html><body style='font-family:Segoe UI,sans-serif; font-size:10px; color:#94a3b8;'>" +
                "1. Go to <b>Aiven.io</b> (MySQL & PostgreSQL free tier) or <b>Neon.tech</b> (Postgres free tier).<br/>" +
                "2. Register for a free account (no credit card required).<br/>" +
                "3. Spin up a new service instance (Choose <b>Free Plan</b>).<br/>" +
                "4. Once status says 'Running', proceed to the next step (the tables will be automatically created)." +
                "</body></html>");
        guideText.setEditable(false);
        guideText.setOpaque(false);
        bodyPanel.add(guideText, gbc);

        gbc.gridy = 4;
        gbc.insets = new Insets(15, 0, 0, 0);
        openConsoleBtn = new JButton("🔗 Open Aiven Cloud Console");
        openConsoleBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        openConsoleBtn.putClientProperty("JButton.buttonType", "outlined");
        bodyPanel.add(openConsoleBtn, gbc);

        step1Panel.add(bodyPanel, BorderLayout.CENTER);

        // Event logic
        pgRadio.addActionListener(e -> {
            openConsoleBtn.setText("🔗 Open Neon/Aiven Cloud Console");
        });
        mysqlRadio.addActionListener(e -> {
            openConsoleBtn.setText("🔗 Open Aiven Cloud Console");
        });

        openConsoleBtn.addActionListener(e -> {
            String url = mysqlRadio.isSelected() ? "https://aiven.io" : "https://neon.tech";
            try {
                if (Desktop.isDesktopSupported() && Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
                    Desktop.getDesktop().browse(new URI(url));
                }
            } catch (Exception ex) {
                JOptionPane.showMessageDialog(this, "Could not open browser. Go to: " + url, "Error", JOptionPane.ERROR_MESSAGE);
            }
        });

        cardsPanel.add(step1Panel, "step1");
    }

    private void createStep2Card() {
        JPanel step2Panel = new JPanel(new BorderLayout());

        JPanel titlePanel = new JPanel(new GridLayout(2, 1, 5, 5));
        JLabel header = new JLabel("Step 2: Connect & Finish Setup");
        header.setFont(new Font("Segoe UI", Font.BOLD, 22));
        JLabel desc = new JLabel("Enter your server credentials below to link the application with the database.");
        desc.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        desc.setForeground(Color.GRAY);
        titlePanel.add(header);
        titlePanel.add(desc);
        step2Panel.add(titlePanel, BorderLayout.NORTH);

        JPanel bodyPanel = new JPanel(new GridBagLayout());
        bodyPanel.setBorder(new EmptyBorder(15, 0, 0, 0));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.insets = new Insets(5, 5, 5, 5);

        // Host
        gbc.gridx = 0; gbc.gridy = 0; gbc.weightx = 0.2;
        bodyPanel.add(new JLabel("Host:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.8;
        hostField = new JTextField();
        hostField.putClientProperty("JTextField.placeholderText", "E.g. pg-ems-aivencloud.com");
        bodyPanel.add(hostField, gbc);

        // Port
        gbc.gridx = 0; gbc.gridy = 1; gbc.weightx = 0.2;
        bodyPanel.add(new JLabel("Port:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.8;
        portField = new JTextField();
        portField.putClientProperty("JTextField.placeholderText", "E.g. 5432 or 26234");
        bodyPanel.add(portField, gbc);

        // Database Name
        gbc.gridx = 0; gbc.gridy = 2; gbc.weightx = 0.2;
        bodyPanel.add(new JLabel("DB Name:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.8;
        dbNameField = new JTextField("defaultdb");
        bodyPanel.add(dbNameField, gbc);

        // User
        gbc.gridx = 0; gbc.gridy = 3; gbc.weightx = 0.2;
        bodyPanel.add(new JLabel("Username:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.8;
        userField = new JTextField("avnadmin");
        bodyPanel.add(userField, gbc);

        // Password
        gbc.gridx = 0; gbc.gridy = 4; gbc.weightx = 0.2;
        bodyPanel.add(new JLabel("Password:"), gbc);
        gbc.gridx = 1; gbc.weightx = 0.8;
        passField = new JPasswordField();
        bodyPanel.add(passField, gbc);

        // Status Label
        gbc.gridx = 0; gbc.gridy = 5; gbc.gridwidth = 2;
        statusLabel = new JLabel("Status: Disconnected", SwingConstants.CENTER);
        statusLabel.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        statusLabel.setForeground(Color.GRAY);
        bodyPanel.add(statusLabel, gbc);

        // Test Connection Button
        gbc.gridy = 6;
        testConnectionBtn = new JButton("Test Connection");
        testConnectionBtn.setFont(new Font("Segoe UI", Font.BOLD, 12));
        testConnectionBtn.putClientProperty("JButton.buttonType", "outlined");
        bodyPanel.add(testConnectionBtn, gbc);

        step2Panel.add(bodyPanel, BorderLayout.CENTER);

        testConnectionBtn.addActionListener(e -> testConnection());

        cardsPanel.add(step2Panel, "step2");
    }

    private void navigateSteps(int direction) {
        currentStep += direction;

        if (currentStep == 1) {
            cardLayout.show(cardsPanel, "step1");
            step1Indicator.setFont(new Font("Segoe UI", Font.BOLD, 14));
            step1Indicator.setForeground(UIManager.getColor("Label.foreground"));
            step2Indicator.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            step2Indicator.setForeground(Color.GRAY);
            backBtn.setEnabled(false);
            nextBtn.setEnabled(true);
        } else if (currentStep == 2) {
            cardLayout.show(cardsPanel, "step2");
            step1Indicator.setFont(new Font("Segoe UI", Font.PLAIN, 14));
            step1Indicator.setForeground(Color.GRAY);
            step2Indicator.setFont(new Font("Segoe UI", Font.BOLD, 14));
            step2Indicator.setForeground(UIManager.getColor("Label.foreground"));
            backBtn.setEnabled(true);
            nextBtn.setEnabled(false);
            
            // Set default port based on database engine selection
            if (portField.getText().trim().isEmpty()) {
                portField.setText(pgRadio.isSelected() ? "26234" : "12346"); // Standard Aiven Postgres/MySQL ports
            }
        }
    }

    private String buildJDBCUrl() {
        String host = hostField.getText().trim();
        String port = portField.getText().trim();
        String dbName = dbNameField.getText().trim();

        if (pgRadio.isSelected()) {
            return String.format("jdbc:postgresql://%s:%s/%s?sslmode=require", host, port, dbName);
        } else {
            return String.format("jdbc:mysql://%s:%s/%s?sslMode=REQUIRED", host, port, dbName);
        }
    }

    private void testConnection() {
        String host = hostField.getText().trim();
        String port = portField.getText().trim();
        String dbName = dbNameField.getText().trim();
        String user = userField.getText().trim();
        String pass = new String(passField.getPassword());

        if (host.isEmpty() || port.isEmpty() || dbName.isEmpty() || user.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Please fill out all connection fields!", "Warning", JOptionPane.WARNING_MESSAGE);
            return;
        }

        String jdbcUrl = buildJDBCUrl();
        statusLabel.setText("Connecting and auto-initializing tables...");
        statusLabel.setForeground(Color.ORANGE);
        testConnectionBtn.setEnabled(false);

        new Thread(() -> {
            boolean success = DBConnection.testConnection(jdbcUrl, user, pass);
            SwingUtilities.invokeLater(() -> {
                testConnectionBtn.setEnabled(true);
                if (success) {
                    statusLabel.setText("Connection successful! Server linked.");
                    statusLabel.setForeground(new Color(40, 167, 69));
                    finishBtn.setEnabled(true);
                } else {
                    statusLabel.setText("Connection failed. Check host, port, and credentials.");
                    statusLabel.setForeground(Color.RED);
                    finishBtn.setEnabled(false);
                }
            });
        }).start();
    }

    private void saveAndLaunch() {
        String jdbcUrl = buildJDBCUrl();
        String user = userField.getText().trim();
        String pass = new String(passField.getPassword());

        if (DBConnection.saveConfig(jdbcUrl, user, pass)) {
            DBConnection.getConnection(); // Initialize connection
            JOptionPane.showMessageDialog(this, "Configuration successfully saved!", "Success", JOptionPane.INFORMATION_MESSAGE);
            dispose();
            new LoginFrame();
        } else {
            JOptionPane.showMessageDialog(this, "Error saving settings locally.", "Error", JOptionPane.ERROR_MESSAGE);
        }
    }
}
