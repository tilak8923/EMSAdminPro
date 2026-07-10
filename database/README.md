# Database Setup & macOS Client Run Guide

This guide provides step-by-step instructions on setting up a free database on **Aiven** (MySQL or PostgreSQL), initializing schemas, and launching the client on **macOS** (including bypassing security warnings).

---

## 🗄️ Part 1: Setting up PostgreSQL or MySQL on Aiven (Free)

Aiven provides free-tier instances for both MySQL and PostgreSQL (5GB Storage, 1GB RAM).

### 🚀 Option A: PostgreSQL Setup on Aiven

#### Step 1: Create a PostgreSQL Service
1. Go to [aiven.io](https://aiven.io/) and click **Sign Up** to create a free account.
2. In the dashboard console, click the **Create service** button.
3. Select **PostgreSQL** as the database service.
4. Scroll down and choose the **Free Plan** (it will show $0/month).
5. Pick a cloud provider (e.g., Google Cloud or AWS) and select the region geographically closest to you.
6. Give your service a name (e.g. `ems-postgres`) and click **Create service**.
7. Wait 2-3 minutes. The status will transition from *Rebuilding* to *Running*.

#### Step 2: Extract Your JDBC Connection Details
Under the **Overview** tab of your service dashboard, find the **Connection details** block:
- **Host**: E.g. `ems-postgres-my-project.aivencloud.com`
- **Port**: E.g. `12345`
- **User**: `avnadmin` (Aiven's default master user)
- **Password**: Click the "Eye" icon to show and copy your password.
- **Database Name**: Default is `defaultdb`.

Construct your **JDBC URL** format:
```
jdbc:postgresql://<HOST>:<PORT>/defaultdb?sslmode=require
```
*Example JDBC URL*:
`jdbc:postgresql://ems-postgres-my-project.aivencloud.com:12345/defaultdb?sslmode=require`

#### Step 3: Run the Schema Script
1. Download [DBeaver Community Edition](https://dbeaver.io/) (a free universal database tool).
2. Create a new connection in DBeaver, select **PostgreSQL**, and paste your Host, Port, Username (`avnadmin`), and Password.
3. Once connected, open a SQL editor window.
4. Copy the contents of the [schema-postgres.sql](file:///Users/apple/Desktop/Projects/EmployeeManagementSystem/database/schema-postgres.sql) file.
5. Paste it in DBeaver and click **Execute SQL Script**. Your tables are now created and seeded!

---

### 🚀 Option B: MySQL Setup on Aiven

#### Step 1: Create a MySQL Service
1. In your Aiven Console, click **Create service**.
2. Select **MySQL** as the service.
3. Choose the **Free Plan** ($0/month).
4. Select a region and click **Create service**.
5. Wait for the status to show *Running*.

#### Step 2: Extract Your JDBC Details
In the **Connection details** block:
- **Host**: E.g. `ems-mysql-my-project.aivencloud.com`
- **Port**: E.g. `12346`
- **User**: `avnadmin`
- **Password**: Copy password.
- **Database Name**: Default is `defaultdb`.

Construct your **JDBC URL** format (MySQL requires SSL on Aiven):
```
jdbc:mysql://<HOST>:<PORT>/defaultdb?sslMode=REQUIRED
```
*Example JDBC URL*:
`jdbc:mysql://ems-mysql-my-project.aivencloud.com:12346/defaultdb?sslMode=REQUIRED`

#### Step 3: Run the Schema Script
1. Connect via DBeaver (select **MySQL**) using your Host, Port, Username, and Password.
2. In the SQL Editor, copy and execute the contents of the [schema-mysql.sql](file:///Users/apple/Desktop/Projects/EmployeeManagementSystem/database/schema-mysql.sql) file.

---

## 🖥️ Part 2: How macOS Users Run the Desktop Client

When users download the `EmployeeManagementSystem.zip` from your website on a Mac, they must perform a couple of quick steps to run the application due to macOS's Gatekeeper security.

### Step 1: Install Java
Make sure Java is installed on your Mac. Open Terminal and type:
```bash
java -version
```
If not installed, download the macOS installer from [Adoptium (Temurin)](https://adoptium.net/) or [Amazon Corretto](https://aws.amazon.com/corretto/).

### Step 2: Unzip and Make the Script Executable
1. Double-click the downloaded `EmployeeManagementSystem.zip` to extract it.
2. Open **Terminal** and navigate to your extracted folder, or right-click the extracted folder and select **New Terminal at Folder**.
3. Grant execution permissions to the launcher script by running:
   ```bash
   chmod +x run.sh
   ```

### Step 3: Run the App
Launch the app by executing:
```bash
./run.sh
```

### ⚠️ Resolving macOS Security Warnings (Gatekeeper)
Because the `.jar` and `.sh` files are downloaded from a website and are not signed with an Apple Developer Certificate, macOS might show a warning dialog:
> *"run.sh" cannot be opened because it is from an unidentified developer.*

**How to bypass this:**
1. Click **OK** on the warning popup.
2. Open your Mac's **System Settings** (or System Preferences).
3. Navigate to **Privacy & Security** (scroll down on macOS Ventura and newer).
4. Scroll down to the **Security** section. You will see a message:
   > *"run.sh" was blocked from use because it is not from an identified developer.*
5. Click **Open Anyway** and enter your Mac login password.
6. Return to your Terminal and run `./run.sh` again. Click **Open** on the final confirmation prompt. The app will launch and run perfectly!
