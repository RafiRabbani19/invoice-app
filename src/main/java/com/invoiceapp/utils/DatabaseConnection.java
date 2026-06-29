package com.invoiceapp.utils;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {

    // IMPORTANT: Change these according to your MySQL configuration
    private static final String URL = "jdbc:mysql://localhost:3306/invoice_db?useSSL=false&serverTimezone=UTC";
    private static final String USER = "root";
    private static final String PASSWORD = "";

    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            return DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (ClassNotFoundException e) {
            System.err.println("MySQL JDBC Driver not found. " + e.getMessage());
            throw new SQLException(e);
        }
    }

    public static void initializeDatabase() throws SQLException {
        String serverUrl = "jdbc:mysql://localhost:3306/?useSSL=false&serverTimezone=UTC";
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("MySQL JDBC Driver not found.", e);
        }

        // 1. Create database if not exists
        try (Connection conn = DriverManager.getConnection(serverUrl, USER, PASSWORD);
                java.sql.Statement stmt = conn.createStatement()) {
            stmt.executeUpdate("CREATE DATABASE IF NOT EXISTS invoice_db");
        }

        // 2. Check if tables exist by querying the database
        boolean tablesExist = false;
        try (Connection conn = getConnection();
                java.sql.Statement stmt = conn.createStatement();
                java.sql.ResultSet rs = stmt.executeQuery("SHOW TABLES")) {
            if (rs.next()) {
                tablesExist = true; // Tables already exist
            }
        } catch (SQLException e) {
            // Database or tables do not exist yet
            tablesExist = false;
        }

        // 3. If no tables exist, read and execute init_db.sql
        if (!tablesExist) {
            java.io.File sqlFile = new java.io.File("init_db.sql");
            if (!sqlFile.exists()) {
                System.err.println("init_db.sql file not found at: " + sqlFile.getAbsolutePath());
                return;
            }

            try (Connection conn = getConnection();
                    java.sql.Statement stmt = conn.createStatement()) {

                StringBuilder sb = new StringBuilder();
                try (java.io.BufferedReader reader = new java.io.BufferedReader(new java.io.FileReader(sqlFile))) {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        String trimmed = line.trim();
                        // Skip empty lines and SQL comments
                        if (trimmed.isEmpty() || trimmed.startsWith("--") || trimmed.startsWith("/*")) {
                            continue;
                        }
                        sb.append(line).append("\n");
                    }
                }

                // Split statements by semicolon and run them
                String[] statements = sb.toString().split(";");
                for (String sql : statements) {
                    String trimmedSql = sql.trim();
                    if (!trimmedSql.isEmpty() && !trimmedSql.toUpperCase().startsWith("USE")) {
                        stmt.execute(trimmedSql);
                    }
                }
                System.out.println("Database invoice_db tables successfully initialized automatically.");

                // 4. Insert dummy data for demo
                String defaultPass = org.mindrot.jbcrypt.BCrypt.hashpw("admin", org.mindrot.jbcrypt.BCrypt.gensalt());
                stmt.executeUpdate("INSERT INTO users (username, password) VALUES ('admin', '" + defaultPass + "')");

                stmt.executeUpdate(
                        "INSERT INTO customers (id, name, contact, email) VALUES (1, 'PT. Astra International', '08123456789', 'contact@astra.co.id')");
                stmt.executeUpdate(
                        "INSERT INTO customers (id, name, contact, email) VALUES (2, 'CV. Maju Bersama', '08987654321', 'info@majubersama.com')");
                stmt.executeUpdate(
                        "INSERT INTO customers (id, name, contact, email) VALUES (3, 'Budi Santoso', '08554433221', 'budi.santoso@gmail.com')");

                stmt.executeUpdate(
                        "INSERT INTO invoices (invoice_number, customer_id, amount, issued_date, due_date, status) " +
                                "VALUES ('INV-001', 1, 15000000.00, DATE_SUB(CURDATE(), INTERVAL 10 DAY), DATE_ADD(CURDATE(), INTERVAL 10 DAY), 'PAID')");
                stmt.executeUpdate(
                        "INSERT INTO invoices (invoice_number, customer_id, amount, issued_date, due_date, status) " +
                                "VALUES ('INV-002', 1, 25000000.00, DATE_SUB(CURDATE(), INTERVAL 5 DAY), DATE_ADD(CURDATE(), INTERVAL 15 DAY), 'UNPAID')");
                stmt.executeUpdate(
                        "INSERT INTO invoices (invoice_number, customer_id, amount, issued_date, due_date, status) " +
                                "VALUES ('INV-003', 2, 8500000.00, DATE_SUB(CURDATE(), INTERVAL 20 DAY), DATE_SUB(CURDATE(), INTERVAL 5 DAY), 'OVERDUE')");
                stmt.executeUpdate(
                        "INSERT INTO invoices (invoice_number, customer_id, amount, issued_date, due_date, status) " +
                                "VALUES ('INV-004', 3, 3200000.00, DATE_SUB(CURDATE(), INTERVAL 2 DAY), DATE_ADD(CURDATE(), INTERVAL 12 DAY), 'UNPAID')");

                stmt.executeUpdate(
                        "INSERT INTO activity_logs (invoice_id, action_type, description) VALUES (1, 'CREATED', 'Invoice INV-001 created automatically')");
                stmt.executeUpdate(
                        "INSERT INTO activity_logs (invoice_id, action_type, description) VALUES (1, 'PAID', 'Invoice INV-001 marked as PAID')");
                stmt.executeUpdate(
                        "INSERT INTO activity_logs (invoice_id, action_type, description) VALUES (2, 'CREATED', 'Invoice INV-002 created automatically')");
                stmt.executeUpdate(
                        "INSERT INTO activity_logs (invoice_id, action_type, description) VALUES (3, 'CREATED', 'Invoice INV-003 created automatically')");
                stmt.executeUpdate(
                        "INSERT INTO activity_logs (invoice_id, action_type, description) VALUES (4, 'CREATED', 'Invoice INV-004 created automatically')");

                System.out.println("Dummy data inserted successfully.");
            } catch (java.io.IOException e) {
                throw new SQLException("Failed to read init_db.sql file.", e);
            }
        }
    }
}
