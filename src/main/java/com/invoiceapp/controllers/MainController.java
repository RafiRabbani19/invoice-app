package com.invoiceapp.controllers;

import com.invoiceapp.utils.Session;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.layout.StackPane;
import javafx.scene.control.Label;
import java.io.IOException;

public class MainController {

    @FXML
    private StackPane contentArea;

    @FXML
    private Label adminNameLabel;

    @FXML
    public void initialize() {
        String username = Session.getLoggedInUsername();
        adminNameLabel.setText(username != null ? username : "Admin User");
        loadView("Dashboard.fxml");
    }

    @FXML
    private void showDashboard() {
        loadView("Dashboard.fxml");
    }

    @FXML
    private void showInvoices() {
        loadView("Invoices.fxml");
    }

    @FXML
    private void showCustomers() {
        loadView("Customers.fxml");
    }

    @FXML
    private void handleLogout() {
        try {
            com.invoiceapp.Main.setRoot("views/Login.fxml", "Login - Invoice App");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    private void loadView(String fxml) {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/invoiceapp/views/" + fxml));
            Parent view = loader.load();
            contentArea.getChildren().clear();
            contentArea.getChildren().add(view);
        } catch (IOException e) {
            e.printStackTrace();
            System.err.println("Failed to load view: " + fxml);
        }
    }
}
