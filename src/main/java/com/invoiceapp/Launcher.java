package com.invoiceapp;

import com.invoiceapp.utils.DatabaseConnection;
import java.sql.SQLException;
import javax.swing.JOptionPane;

public class Launcher {
    public static void main(String[] args) {
        try {
            // Automatically setup database and tables if missing
            DatabaseConnection.initializeDatabase();
        } catch (SQLException e) {
            System.err.println("Database initialization failed: " + e.getMessage());
            // Show a friendly popup dialog if MySQL connection fails
            JOptionPane.showMessageDialog(null,
                "Gagal menghubungkan ke database MySQL.\n" +
                "Pastikan MySQL di XAMPP Anda sudah dinyalakan/aktif!\n\n" +
                "Error Detail:\n" + e.getMessage(),
                "Koneksi Database Gagal",
                JOptionPane.ERROR_MESSAGE);
            System.exit(1);
        }
        Main.main(args);
    }
}
