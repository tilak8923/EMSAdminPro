-- Employee Management System - MySQL Database Schema
-- Multi-Tenant Server-Connected Architecture

-- 1. Create Users Table (for credentials)
CREATE TABLE IF NOT EXISTS users (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL DEFAULT 'USER'
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 2. Create Department Table (scoped to a user)
CREATE TABLE IF NOT EXISTS department (
    dept_id INT AUTO_INCREMENT PRIMARY KEY,
    dept_name VARCHAR(100) NOT NULL,
    user_id INT NOT NULL,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
    UNIQUE KEY uq_dept_user (dept_name, user_id)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- 3. Create Employee Table (scoped to a user)
CREATE TABLE IF NOT EXISTS employee (
    emp_id INT AUTO_INCREMENT PRIMARY KEY,
    emp_name VARCHAR(100) NOT NULL,
    dept_id INT,
    salary DECIMAL(12, 2) NOT NULL,
    join_date DATE NOT NULL,
    user_id INT NOT NULL,
    FOREIGN KEY (dept_id) REFERENCES department(dept_id) ON DELETE SET NULL,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci;

-- --------------------------------------------------------
-- Seeding Initial Demo Data
-- --------------------------------------------------------

-- Seed Default Accounts
INSERT INTO users (user_id, username, password, role) VALUES 
(1, 'admin', 'admin123', 'ADMIN'),
(2, 'user', 'user123', 'USER')
ON DUPLICATE KEY UPDATE username=username;

-- Seed Departments for admin account (user_id = 1)
INSERT INTO department (dept_id, dept_name, user_id) VALUES 
(1, 'Human Resources', 1),
(2, 'Engineering', 1),
(3, 'Sales', 1)
ON DUPLICATE KEY UPDATE dept_name=dept_name;

-- Seed Departments for user account (user_id = 2)
INSERT INTO department (dept_id, dept_name, user_id) VALUES 
(4, 'Marketing', 2),
(5, 'Finance', 2)
ON DUPLICATE KEY UPDATE dept_name=dept_name;

-- Seed Sample Employees for admin account (user_id = 1)
INSERT INTO employee (emp_name, dept_id, salary, join_date, user_id) VALUES 
('Alice Smith', 2, 85000.00, '2024-01-15', 1),
('Bob Jones', 2, 92000.00, '2023-06-20', 1),
('Charlie Brown', 1, 60000.00, '2025-03-10', 1)
ON DUPLICATE KEY UPDATE emp_name=emp_name;

-- Seed Sample Employees for user account (user_id = 2)
INSERT INTO employee (emp_name, dept_id, salary, join_date, user_id) VALUES 
('Diana Prince', 4, 75000.00, '2024-08-01', 2),
('Evan Wright', 4, 68000.00, '2024-11-12', 2),
('Fiona Gallagher', 5, 80000.00, '2023-12-01', 2)
ON DUPLICATE KEY UPDATE emp_name=emp_name;
