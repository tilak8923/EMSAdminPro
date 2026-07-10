package com.example.db;

import java.io.*;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

public class DBConnection {
    private static final String CONFIG_DIR = System.getProperty("user.home") + File.separator + ".employee_management";
    private static final String CONFIG_FILE = CONFIG_DIR + File.separator + "db.properties";
    private static Connection connection = null;

    private static String dbUrl = "";
    private static String dbUser = "";
    private static String dbPassword = "";

    static {
        loadConfig();
    }

    public static boolean loadConfig() {
        File dir = new File(CONFIG_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        File file = new File(CONFIG_FILE);
        if (file.exists()) {
            try (InputStream input = new FileInputStream(file)) {
                Properties prop = new Properties();
                prop.load(input);
                dbUrl = prop.getProperty("db.url");
                dbUser = prop.getProperty("db.user");
                dbPassword = prop.getProperty("db.password");
                return dbUrl != null && !dbUrl.trim().isEmpty();
            } catch (IOException ex) {
                System.out.println("Error reading config: " + ex.getMessage());
            }
        }
        // Defaults if no config file is found
        dbUrl = "";
        dbUser = "";
        dbPassword = "";
        return false;
    }

    public static boolean saveConfig(String url, String user, String password) {
        File dir = new File(CONFIG_DIR);
        if (!dir.exists()) {
            dir.mkdirs();
        }
        try (OutputStream output = new FileOutputStream(CONFIG_FILE)) {
            Properties prop = new Properties();
            prop.setProperty("db.url", url);
            prop.setProperty("db.user", user);
            prop.setProperty("db.password", password);
            prop.store(output, "Database Configuration");
            dbUrl = url;
            dbUser = user;
            dbPassword = password;
            closeConnection(); // Force reconnect on next getConnection()
            return true;
        } catch (IOException io) {
            System.out.println("Error saving config: " + io.getMessage());
            return false;
        }
    }

    public static Connection getConnection() {
        if (connection == null) {
            if (dbUrl.isEmpty()) {
                return null;
            }
            try {
                if (dbUrl.startsWith("jdbc:postgresql:")) {
                    Class.forName("org.postgresql.Driver");
                } else {
                    Class.forName("com.mysql.cj.jdbc.Driver");
                }
                connection = DriverManager.getConnection(dbUrl, dbUser, dbPassword);
                System.out.println("Database connected successfully!");
                
                // Auto-initialize tables if missing
                initializeDatabase(connection);
                
            } catch (Exception e) {
                System.out.println("Connection failed: " + e.getMessage());
                connection = null;
            }
        }
        return connection;
    }

    public static boolean testConnection(String url, String user, String password) {
        try {
            if (url.startsWith("jdbc:postgresql:")) {
                Class.forName("org.postgresql.Driver");
            } else {
                Class.forName("com.mysql.cj.jdbc.Driver");
            }
            try (Connection conn = DriverManager.getConnection(url, user, password)) {
                if (conn != null) {
                    // Check and auto-create tables during testing as well, so tables are ready!
                    initializeDatabase(conn);
                    return true;
                }
            }
        } catch (Exception e) {
            System.out.println("Test connection failed: " + e.getMessage());
        }
        return false;
    }

    private static void initializeDatabase(Connection conn) {
        try {
            String dbProductName = conn.getMetaData().getDatabaseProductName().toLowerCase();
            boolean isPostgres = dbProductName.contains("postgresql");
            
            // Check if users table exists by querying it
            boolean tableExists = false;
            try (Statement checkSt = conn.createStatement()) {
                checkSt.executeQuery(isPostgres ? "SELECT 1 FROM users LIMIT 1" : "SELECT 1 FROM users LIMIT 1");
                tableExists = true;
            } catch (SQLException e) {
                // Table doesn't exist
                tableExists = false;
            }
            
            if (!tableExists) {
                System.out.println("Initializing database tables on server...");
                String[] queries;
                if (isPostgres) {
                    queries = new String[]{
                        "CREATE TABLE IF NOT EXISTS users (user_id SERIAL PRIMARY KEY, username VARCHAR(50) NOT NULL UNIQUE, password VARCHAR(255) NOT NULL, role VARCHAR(20) NOT NULL DEFAULT 'USER')",
                        "CREATE TABLE IF NOT EXISTS department (dept_id SERIAL PRIMARY KEY, dept_name VARCHAR(100) NOT NULL, user_id INT NOT NULL REFERENCES users(user_id) ON DELETE CASCADE, CONSTRAINT uq_dept_user UNIQUE (dept_name, user_id))",
                        "CREATE TABLE IF NOT EXISTS employee (emp_id SERIAL PRIMARY KEY, emp_name VARCHAR(100) NOT NULL, dept_id INT REFERENCES department(dept_id) ON DELETE SET NULL, salary DECIMAL(12, 2) NOT NULL, join_date DATE NOT NULL, user_id INT NOT NULL REFERENCES users(user_id) ON DELETE CASCADE)",
                        "INSERT INTO users (username, password, role) VALUES ('admin', 'admin123', 'ADMIN') ON CONFLICT (username) DO NOTHING"
                    };
                } else {
                    queries = new String[]{
                        "CREATE TABLE IF NOT EXISTS users (user_id INT AUTO_INCREMENT PRIMARY KEY, username VARCHAR(50) NOT NULL UNIQUE, password VARCHAR(255) NOT NULL, role VARCHAR(20) NOT NULL DEFAULT 'USER') ENGINE=InnoDB DEFAULT CHARSET=utf8mb4",
                        "CREATE TABLE IF NOT EXISTS department (dept_id INT AUTO_INCREMENT PRIMARY KEY, dept_name VARCHAR(100) NOT NULL, user_id INT NOT NULL, FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE, UNIQUE KEY uq_dept_user (dept_name, user_id)) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4",
                        "CREATE TABLE IF NOT EXISTS employee (emp_id INT AUTO_INCREMENT PRIMARY KEY, emp_name VARCHAR(100) NOT NULL, dept_id INT, salary DECIMAL(12, 2) NOT NULL, join_date DATE NOT NULL, user_id INT NOT NULL, FOREIGN KEY (dept_id) REFERENCES department(dept_id) ON DELETE SET NULL, FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4",
                        "INSERT INTO users (username, password, role) VALUES ('admin', 'admin123', 'ADMIN') ON DUPLICATE KEY UPDATE username=username"
                    };
                }
                
                try (Statement stmt = conn.createStatement()) {
                    for (String q : queries) {
                        stmt.execute(q);
                    }
                    System.out.println("Database tables initialized successfully on server!");
                }
            }
        } catch (Exception e) {
            System.out.println("Error initializing database tables: " + e.getMessage());
        }
    }

    public static void closeConnection() {
        if (connection != null) {
            try {
                connection.close();
            } catch (SQLException e) {
                // Ignore
            }
            connection = null;
        }
    }

    public static String getDbUrl() { return dbUrl; }
    public static String getDbUser() { return dbUser; }
    public static String getDbPassword() { return dbPassword; }
}