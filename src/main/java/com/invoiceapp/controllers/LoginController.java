package com.invoiceapp.controllers;

import com.invoiceapp.dao.UserDao;
import com.invoiceapp.utils.Session;
import javafx.fxml.FXML;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.control.Label;
import javafx.event.ActionEvent;

public class LoginController {

    @FXML
    private TextField usernameField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private Label errorLabel;

    private final UserDao userDao = new UserDao();

    @FXML
    private void handleLogin(ActionEvent event) {
        String username = usernameField.getText().trim();
        String password = passwordField.getText();

        if (username.isEmpty() || password.isEmpty()) {
            errorLabel.setText("Please enter username and password.");
            return;
        }

        // Authenticate via DB
        if (userDao.authenticate(username, password)) {
            errorLabel.setStyle("-fx-text-fill: green;");
            errorLabel.setText("Login successful!");
            
            // Set session
            Session.setLoggedInUsername(username);

            // Transition to Main Dashboard
            try {
                com.invoiceapp.Main.setRoot("views/Main.fxml", "Dashboard - Invoice App");
            } catch (Exception e) {
                e.printStackTrace();
            }
        } else {
            errorLabel.setStyle("-fx-text-fill: red;");
            errorLabel.setText("Invalid username or password.");
        }
    }

    @FXML
    private void handleRegisterLink(ActionEvent event) {
        // Transition to Register Screen
        try {
            com.invoiceapp.Main.setRoot("views/Register.fxml", "Register - Invoice App");
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
