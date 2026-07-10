# Database Optimization Guide for Aiven (MySQL & PostgreSQL)

This guide documents the best practices for optimizing the database performance, connection efficiency, and indexing for your Employee Management System when hosted on Aiven.

---

## ⚡ 1. Apply Database Indexes
Currently, the application performs searches by employee names and filters by departments. Without indexes, the database has to scan every single row (a full table scan), which becomes slow as the dataset grows.

### Optimize Queries by Adding Indexes
Execute the following SQL commands in your database client (e.g. DBeaver) to speed up search and filter queries:

```sql
-- Speed up employee searches by name (e.g. LIKE queries)
CREATE INDEX idx_employee_name ON employee(emp_name);

-- Speed up filtering employees by department
CREATE INDEX idx_employee_dept ON employee(dept_id);

-- Speed up tenant filtering by user_id (crucial for multi-tenancy)
CREATE INDEX idx_employee_user ON employee(user_id);
CREATE INDEX idx_dept_user ON department(user_id);
```

> [!NOTE]
> Unique constraints (like `username` in `users` and `(dept_name, user_id)` in `department`) automatically create indexes in both MySQL and PostgreSQL.

---

## 🔌 2. Enable Connection Pooling (PgBouncer for PostgreSQL)
Desktop applications establish separate connections for each client. If many users run the application at the same time, the database server might run out of connection slots.

Aiven PostgreSQL has a built-in connection pooler called **PgBouncer** that queues and reuse connections:
1. Log in to your **Aiven Console** and select your PostgreSQL service.
2. In the sidebar menu, click **Connection pooler**.
3. Click **Create connection pool**.
4. Enter the details:
   - **Pool Name**: `ems-pool`
   - **Database**: `defaultdb`
   - **Username**: `avnadmin`
   - **Pool Mode**: Select **Transaction** (highly recommended for desktop clients).
   - **Pool Size**: E.g., `20`
5. Click **Create pool**.
6. The connection pooler will give you a new port and service URI (typically port `26234` or similar). Update your application's JDBC URL to point to this new port. This will allow your database to handle thousands of concurrent desktop clients easily!

---

## 📊 3. Monitor and Identify Slow Queries
Aiven provides real-time query metrics to help you find bottlenecks:
1. Select your service in the **Aiven Console**.
2. Click **Query Statistics** in the sidebar.
3. Review the table of queries. Look for queries with:
   - High **Total Time** (takes a long time to run overall).
   - High **Mean Time** (slow every time it runs).
   - High **Rows Written** or **Rows Read**.
4. If a query like `SELECT * FROM employee WHERE emp_name LIKE ...` appears at the top of the slow queries list, it means the `idx_employee_name` index is missing or needs rebuilding.

---

## 🧠 4. Tuning Server Parameters (Aiven Console)
Under the **Service Settings** tab in your Aiven Console, scroll to **Advanced configuration** and click **Add configuration option**:
- **`autovacuum` (PostgreSQL)**: Make sure Autovacuum is enabled. It automatically cleans up dead rows from deleted/updated employees and updates query planner statistics.
- **`innodb_buffer_pool_size` (MySQL)**: For larger plans, ensure the buffer pool is set to 70-80% of available RAM so the database can cache tables directly in memory.
