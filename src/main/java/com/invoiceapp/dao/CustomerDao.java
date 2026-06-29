package com.invoiceapp.dao;

import com.invoiceapp.models.Customer;
import com.invoiceapp.utils.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class CustomerDao {

    public int createCustomer(String name, String contact, String email) {
        String sql = "INSERT INTO customers (name, contact, email) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
             
            stmt.setString(1, name);
            stmt.setString(2, contact);
            stmt.setString(3, email);
            
            int affected = stmt.executeUpdate();
            if (affected > 0) {
                try (ResultSet rs = stmt.getGeneratedKeys()) {
                    if (rs.next()) {
                        return rs.getInt(1);
                    }
                }
            }
        } catch (SQLException e) {
            System.err.println("Error creating customer: " + e.getMessage());
        }
        return -1;
    }

    public Customer getCustomerByName(String name) {
        String sql = "SELECT id, name, contact, email FROM customers WHERE name = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
             
            stmt.setString(1, name);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return new Customer(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("contact"),
                        rs.getString("email"),
                        0.0,
                        "PAID"
                    );
                }
            }
        } catch (SQLException e) {
            System.err.println("Error getting customer by name: " + e.getMessage());
        }
        return null;
    }

    public Customer getCustomerById(int id) {
        String sql = "SELECT id, name, contact, email FROM customers WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
             
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return new Customer(
                        rs.getInt("id"),
                        rs.getString("name"),
                        rs.getString("contact"),
                        rs.getString("email"),
                        0.0,
                        "PAID"
                    );
                }
            }
        } catch (SQLException e) {
            System.err.println("Error getting customer by ID: " + e.getMessage());
        }
        return null;
    }

    public boolean updateCustomer(Customer customer) {
        String sql = "UPDATE customers SET name = ?, contact = ?, email = ? WHERE id = ?";
        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
             
            stmt.setString(1, customer.getName());
            stmt.setString(2, customer.getContact());
            stmt.setString(3, customer.getEmail());
            stmt.setInt(4, customer.getId());
            
            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            System.err.println("Error updating customer: " + e.getMessage());
            return false;
        }
    }

    public List<Customer> getAllCustomers() {
        List<Customer> customers = new ArrayList<>();
        // Query to get customer details and calculate outstanding and risk segment based on invoices
        String sql = "SELECT c.id, c.name, c.contact, c.email, " +
                     "COALESCE(SUM(CASE WHEN i.status != 'PAID' THEN i.amount ELSE 0 END), 0) as outstanding, " +
                     "SUM(CASE WHEN i.status = 'OVERDUE' THEN 1 ELSE 0 END) as overdue_count " +
                     "FROM customers c " +
                     "LEFT JOIN invoices i ON c.id = i.customer_id " +
                     "GROUP BY c.id";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                int id = rs.getInt("id");
                String name = rs.getString("name");
                String contact = rs.getString("contact");
                String email = rs.getString("email");
                double outstanding = rs.getDouble("outstanding");
                int overdueCount = rs.getInt("overdue_count");

                String riskSegment = "PAID";
                if (outstanding > 0) {
                    riskSegment = overdueCount > 0 ? "OVERDUE" : "UNPAID";
                }

                customers.add(new Customer(id, name, contact, email, outstanding, riskSegment));
            }
        } catch (SQLException e) {
            System.err.println("Error getting customers: " + e.getMessage());
        }
        return customers;
    }
}
