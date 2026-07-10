import React, { useState } from 'react';

function App() {
  const [activeSchema, setActiveSchema] = useState('mysql');
  const [copyText, setCopyText] = useState('Copy Code');

  const mysqlSchema = `-- Employee Management System - MySQL Multi-Tenant Schema
CREATE TABLE users (
    user_id INT AUTO_INCREMENT PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL DEFAULT 'USER'
);

CREATE TABLE department (
    dept_id INT AUTO_INCREMENT PRIMARY KEY,
    dept_name VARCHAR(100) NOT NULL,
    user_id INT NOT NULL,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE,
    UNIQUE KEY uq_dept_user (dept_name, user_id)
);

CREATE TABLE employee (
    emp_id INT AUTO_INCREMENT PRIMARY KEY,
    emp_name VARCHAR(100) NOT NULL,
    dept_id INT,
    salary DECIMAL(12, 2) NOT NULL,
    join_date DATE NOT NULL,
    user_id INT NOT NULL,
    FOREIGN KEY (dept_id) REFERENCES department(dept_id) ON DELETE SET NULL,
    FOREIGN KEY (user_id) REFERENCES users(user_id) ON DELETE CASCADE
);

-- Seed Default Accounts (Optional)
INSERT INTO users (username, password, role) VALUES ('admin', 'admin123', 'ADMIN');
INSERT INTO users (username, password, role) VALUES ('user', 'user123', 'USER');`;

  const postgresSchema = `-- Employee Management System - PostgreSQL Multi-Tenant Schema
CREATE TABLE users (
    user_id SERIAL PRIMARY KEY,
    username VARCHAR(50) NOT NULL UNIQUE,
    password VARCHAR(255) NOT NULL,
    role VARCHAR(20) NOT NULL DEFAULT 'USER'
);

CREATE TABLE department (
    dept_id SERIAL PRIMARY KEY,
    dept_name VARCHAR(100) NOT NULL,
    user_id INT NOT NULL REFERENCES users(user_id) ON DELETE CASCADE,
    CONSTRAINT uq_dept_user UNIQUE (dept_name, user_id)
);

CREATE TABLE employee (
    emp_id SERIAL PRIMARY KEY,
    emp_name VARCHAR(100) NOT NULL,
    dept_id INT REFERENCES department(dept_id) ON DELETE SET NULL,
    salary DECIMAL(12, 2) NOT NULL,
    join_date DATE NOT NULL,
    user_id INT NOT NULL REFERENCES users(user_id) ON DELETE CASCADE
);

-- Seed Default Accounts (Optional)
INSERT INTO users (username, password, role) VALUES ('admin', 'admin123', 'ADMIN');
INSERT INTO users (username, password, role) VALUES ('user', 'user123', 'USER');`;

  const copyToClipboard = () => {
    const codeToCopy = activeSchema === 'mysql' ? mysqlSchema : postgresSchema;
    navigator.clipboard.writeText(codeToCopy).then(() => {
      setCopyText('Copied! ✓');
      setTimeout(() => {
        setCopyText('Copy Code');
      }, 2000);
    });
  };

  return (
    <div className="container">
      {/* Header bar */}
      <header className="navbar" id="home">
        <div className="logo">
          <img src="./logo-circle.png" alt="EMS Logo" style={{ height: '40px', width: '40px', marginRight: '10px' }} />
          <span>EMS Admin Pro</span>
        </div>
        <div style={{ display: 'flex', alignItems: 'center', gap: '15px' }}>
          <span className="badge-prod">v1.0.0 Stable</span>
          <a href="#download" className="btn btn-secondary" style={{ padding: '0.5rem 1rem', fontSize: '0.9rem' }}>
            Get Started
          </a>
        </div>
      </header>

      {/* Hero section */}
      <section className="hero">
        <h1>Cloud-Connected Multi-Tenant Employee Manager</h1>
        <p>
          A sleek, modern desktop client built for database administrators. Connect to your central cloud database 
          server. When you register a new account, you instantly claim your own private, isolated workspace for 
          managing employee directories and departments.
        </p>
        <div className="cta-group" id="download">
          <a href="/EMSAdminPro.exe" className="btn btn-primary" download>
            🪟 Download for Windows (.exe)
          </a>
          <a href="/EMSAdminPro-1.0.dmg" className="btn btn-primary" download>
            🍏 Download for macOS (.dmg)
          </a>
          <a href="#schema" className="btn btn-secondary">
            ⚡ Reference SQL Schema
          </a>
        </div>
      </section>

      {/* Features Grid */}
      <section style={{ marginBottom: '8rem' }}>
        <h2 className="section-title">Production Features</h2>
        <p className="section-subtitle">
          Enjoy local cross-platform speeds backed by server-side multi-tenant data isolation.
        </p>
        
        <div className="features-grid">
          <div className="feature-card">
            <span className="feature-icon">🛡️</span>
            <h3>SaaS Data Isolation</h3>
            <p>
              All employees and departments are bound to your user account. Multiple admins can register on the same database server and only see their own workspace.
            </p>
          </div>
          
          <div className="feature-card">
            <span className="feature-icon">🐳</span>
            <h3>Multi-Engine Compatible</h3>
            <p>
              Includes native JDBC drivers for both MySQL and PostgreSQL. Spin up your server on free providers like Aiven or Neon and start hosting directories.
            </p>
          </div>

          <div className="feature-card">
            <span className="feature-icon">🎨</span>
            <h3>Sleek FlatLaf UI Theme</h3>
            <p>
              Features a professional dark mode interface with custom row heights, padded grid tables, and clear visual indicators.
            </p>
          </div>

          <div className="feature-card">
            <span className="feature-icon">📋</span>
            <h3>Validated Form Dialogs</h3>
            <p>
              No raw prompts. Structured forms feature text validation, salary number checks, and dynamic department selection combo boxes.
            </p>
          </div>

          <div className="feature-card">
            <span className="feature-icon">📈</span>
            <h3>Real-Time KPI Analytics</h3>
            <p>
              Live dashboard tiles compute employee counts, average corporate salaries, and active departments directly using SQL aggregations.
            </p>
          </div>

          <div className="feature-card">
            <span className="feature-icon">📤</span>
            <h3>One-Click CSV Export</h3>
            <p>
              Quickly compile directory listings and filter sets into production-ready CSV files with a standard OS Save dialog.
            </p>
          </div>
        </div>
      </section>

      {/* SQL Schema Section */}
      <section className="schema-section" id="schema">
        <div className="schema-header">
          <div className="schema-title-desc">
            <h3>Database Schema Reference</h3>
            <p>Tables are automatically created by the client app, but you can inspect or run the SQL schemas manually here if needed.</p>
          </div>
          <div className="schema-toggle">
            <button 
              className={`schema-tab \${activeSchema === 'mysql' ? 'active' : ''}`}
              onClick={() => setActiveSchema('mysql')}
            >
              MySQL
            </button>
            <button 
              className={`schema-tab \${activeSchema === 'postgres' ? 'active' : ''}`}
              onClick={() => setActiveSchema('postgres')}
            >
              PostgreSQL
            </button>
          </div>
        </div>

        <div className="code-container">
          <div className="code-header">
            <span className="code-lang">{activeSchema === 'mysql' ? 'MySQL Dialect' : 'PostgreSQL Dialect'}</span>
            <button className="btn-copy" onClick={copyToClipboard}>
              {copyText}
            </button>
          </div>
          <pre>
            <code>{activeSchema === 'mysql' ? mysqlSchema : postgresSchema}</code>
          </pre>
        </div>
      </section>

      {/* Getting Started Guide */}
      <section className="guide-section" style={{ marginBottom: '8rem' }}>
        <h2 className="section-title">Getting Started</h2>
        <p className="section-subtitle">Follow these quick steps to host your database, run the client, and start organizing records.</p>
        
        <div className="steps-list">
          <div className="step-item">
            <div className="step-num">1</div>
            <h4>Deploy Database</h4>
            <p>
              Create a free PostgreSQL or MySQL service on **Aiven.io** (or Neon). No manual SQL setup is required—the app initializes the tables on first connect!
            </p>
          </div>

          <div className="step-item">
            <div className="step-num">2</div>
            <h4>Download Application</h4>
            <p>
              Download the native client for your platform above: the <strong>.exe</strong> file for Windows or the <strong>.dmg</strong> file for macOS.
            </p>
          </div>

          <div className="step-item">
            <div className="step-num">3</div>
            <h4>Install and Run</h4>
            <p>
              <strong>Windows:</strong> Double-click the downloaded <code>EMSAdminPro.exe</code> to run.
              <br />
              <strong>macOS:</strong> Open <code>EMSAdminPro-1.0.dmg</code> and drag the application to your Applications folder. (Bypass security warning via <em>System Settings &gt; Privacy & Security &gt; Open Anyway</em>).
            </p>
          </div>

          <div className="step-item">
            <div className="step-num">4</div>
            <h4>Connect & Register</h4>
            <p>
              On launch, paste your database JDBC URL and credentials. Click "Create New Account" to register on the server, log in, and begin managing!
            </p>
          </div>
        </div>
      </section>

      {/* Footer */}
      <footer>
        <p>© 2026 EMS Admin Pro Portal. Built for Database Administrators.</p>
        <p style={{ fontSize: '0.8rem', color: '#64748b' }}>
          Still doing it manually? That's adorable! Powered by intelligence.
        </p>
      </footer>
    </div>
  );
}

export default App;
