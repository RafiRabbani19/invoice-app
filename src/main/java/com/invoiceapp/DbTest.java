package com.invoiceapp;

import com.invoiceapp.utils.DatabaseConnection;
import java.sql.Connection;

public class DbTest {
    public static void main(String[] args) {
        try (Connection conn = DatabaseConnection.getConnection()) {
            System.out.println("SUCCESS: Connected to database!");
        } catch (Exception e) {
            System.out.println("FAILED: " + e.getMessage());
        }
    }
}
