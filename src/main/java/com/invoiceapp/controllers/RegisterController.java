package com.invoiceapp.controllers;

import com.invoiceapp.dao.UserDao;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;

import java.io.IOException;

public class RegisterController {

    @FXML
    private TextField usernameField;

    @FXML
    private PasswordField passwordField;

    @FXML
    private PasswordField confirmPasswordField;

    @FXML
    private Label errorLabel;

    private final UserDao userDao = new UserDao();

    @FXML
    private void handleRegister(ActionEvent event) {
        String username = usernameField.getText().trim();
        String password = passwordField.getText();
        String confirmPassword = confirmPasswordField.getText();

        if (username.isEmpty() || password.isEmpty() || confirmPassword.isEmpty()) {
            errorLabel.setText("Please fill out all fields.");
            return;
        }

        if (!password.equals(confirmPassword)) {
            errorLabel.setText("Passwords do not match.");
            return;
        }

        if (userDao.isUsernameTaken(username)) {
            errorLabel.setText("Username is already taken.");
            return;
        }

        boolean success = userDao.register(username, password);
        if (success) {
            errorLabel.setStyle("-fx-text-fill: green;");
            errorLabel.setText("Registration successful! Redirecting to login...");
            
            // Redirect after a short delay (or immediately)
            try {
                com.invoiceapp.Main.setRoot("views/Login.fxml", "Login - Invoice App");
            } catch (IOException e) {
                e.printStackTrace();
            }
        } else {
            errorLabel.setStyle("-fx-text-fill: red;");
            errorLabel.setText("Registration failed. Please try again.");
        }
    }

    @FXML
    private void handleLoginLink(ActionEvent event) {
        try {
            com.invoiceapp.Main.setRoot("views/Login.fxml", "Login - Invoice App");
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
