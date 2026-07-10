# Employee Management System (EMS Admin Pro)

A professional, corporate-grade Employee Directory Management client and deployment ecosystem. This repository is split into clean, modular components for easy maintenance and deployment.

## Repository Structure

```
.
├── desktop/           # Java Swing desktop application (Maven project)
├── database/          # Database schemas (MySQL, PostgreSQL) & Aiven Hosting & Optimization Guides
├── web/               # Vite + React landing page download website
└── README.md          # Workspace instructions
```

---

## 🖥️ Desktop Application (`/desktop`)
The desktop client is a high-performance database manager styled with FlatLaf Dark theme and featuring validated custom dialogs and dynamic connection wizards.

### Native Packing Formats
We use JDK `jpackage` and Maven `launch4j` to compile native execution bundles directly from a macOS developer system:
- **macOS Installer (`.dmg`)**: Builds via `jpackage` containing a self-bundled JVM.
- **Windows Executable (`.exe`)**: Builds via `launch4j` wrapping the JAR for Windows clients.

### Run Locally (Development)
Ensure Java (Java 17, 21, or 24 recommended) and Maven are installed.
```bash
cd desktop
mvn clean compile
mvn exec:java -Dexec.mainClass="com.example.Main"
```

### Build Runnable JAR, Windows EXE, and macOS DMG
To build all outputs on macOS:
```bash
cd desktop
# 1. Recompile and package the JAR and Windows EXE
mvn clean package
# Output: desktop/target/EMSAdminPro.exe

# 2. Package the macOS DMG installer
jpackage --type dmg --input target --dest target/installer --name "EMSAdminPro" --main-jar EmployeeManagementSystem-1.0-SNAPSHOT.jar --main-class com.example.Main
# Output: desktop/target/installer/EMSAdminPro-1.0.dmg
```

---

## 🗄️ Database Management (`/database`)
Contains SQL setup files and guides:
- **[schema-mysql.sql](file:///Users/apple/Desktop/Projects/EmployeeManagementSystem/database/schema-mysql.sql)**: Scoped for multi-tenant MySQL 8+ (e.g. Aiven).
- **[schema-postgres.sql](file:///Users/apple/Desktop/Projects/EmployeeManagementSystem/database/schema-postgres.sql)**: Scoped for PostgreSQL (e.g. Neon or Aiven).
- **[README.md](file:///Users/apple/Desktop/Projects/EmployeeManagementSystem/database/README.md)**: Cloud hosting step-by-step guides for Aiven & Neon free tiers.
- **[OPTIMIZATION_GUIDE.md](file:///Users/apple/Desktop/Projects/EmployeeManagementSystem/database/OPTIMIZATION_GUIDE.md)**: Detailed strategies on indexing, connection pooling (PgBouncer), and monitoring slow queries on Aiven.

---

## 🌐 Landing Page Website (`/web`)
A modern, dark-mode showcase site built with React + Vite and Vanilla CSS. It serves the native installers directly for download.

### Run Locally (Development)
```bash
cd web
npm install
npm run dev
```

### Production Deployment (Vercel)
The website is ready to be hosted on [Vercel](https://vercel.com/):
1. Sign up for a free Vercel account.
2. Link your GitHub repository.
3. Import the `/web` subdirectory as the project root.
4. Click **Deploy**. The native executables (`EMSAdminPro-1.0.dmg` and `EMSAdminPro.exe`) inside `/web/public/` will be hosted on Vercel's CDN and ready for direct user download!
