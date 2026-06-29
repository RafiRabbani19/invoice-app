package com.invoiceapp.dao;

import com.invoiceapp.models.Invoice;
import com.invoiceapp.utils.DatabaseConnection;

import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class InvoiceDao {

    public boolean createInvoice(Invoice invoice) {
        String sql = "INSERT INTO invoices (invoice_number, customer_id, amount, issued_date, due_date, status) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
             
            stmt.setString(1, invoice.getInvoiceNumber());
            stmt.setInt(2, invoice.getCustomerId());
            stmt.setDouble(3, invoice.getAmount());
            stmt.setDate(4, Date.valueOf(invoice.getIssuedDate()));
            stmt.setDate(5, Date.valueOf(invoice.getDueDate()));
            stmt.setString(6, invoice.getStatus());
            
            int affected = stmt.executeUpdate();
            if (affected > 0) {
                try (ResultSet rs = stmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        invoice.setId(rs.getInt(1));
                    }
                }
                return true;
            }
        } catch (SQLException e) {
            System.err.println("Error creating invoice: " + e.getMessage());
        }
        return false;
    }

    public List<Invoice> getAllInvoices() {
        List<Invoice> invoices = new ArrayList<>();
        String sql = "SELECT i.id, i.invoice_number, i.customer_id, c.name as customer_name, i.amount, i.issued_date, i.due_date, i.status " +
                     "FROM invoices i JOIN customers c ON i.customer_id = c.id " +
                     "ORDER BY i.issued_date DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                int id = rs.getInt("id");
                String invoiceNumber = rs.getString("invoice_number");
                int customerId = rs.getInt("customer_id");
                String customerName = rs.getString("customer_name");
                double amount = rs.getDouble("amount");
                LocalDate issuedDate = rs.getDate("issued_date").toLocalDate();
                LocalDate dueDate = rs.getDate("due_date").toLocalDate();
                String status = rs.getString("status");

                invoices.add(new Invoice(id, invoiceNumber, customerId, customerName, amount, issuedDate, dueDate, status));
            }
        } catch (SQLException e) {
            System.err.println("Error getting invoices: " + e.getMessage());
        }
        return invoices;
    }

    public boolean updateInvoiceStatus(int invoiceId, String newStatus) {
        String sql = "UPDATE invoices SET status = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
             
            stmt.setString(1, newStatus);
            stmt.setInt(2, invoiceId);
            
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating invoice status: " + e.getMessage());
        }
        return false;
    }

    public boolean updateInvoice(Invoice invoice) {
        String sql = "UPDATE invoices SET invoice_number = ?, customer_id = ?, amount = ?, issued_date = ?, due_date = ?, status = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
             
            stmt.setString(1, invoice.getInvoiceNumber());
            stmt.setInt(2, invoice.getCustomerId());
            stmt.setDouble(3, invoice.getAmount());
            stmt.setDate(4, Date.valueOf(invoice.getIssuedDate()));
            stmt.setDate(5, Date.valueOf(invoice.getDueDate()));
            stmt.setString(6, invoice.getStatus());
            stmt.setInt(7, invoice.getId());
            
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating invoice: " + e.getMessage());
        }
        return false;
    }
}
