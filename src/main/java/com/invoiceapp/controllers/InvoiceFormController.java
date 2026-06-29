package com.invoiceapp.controllers;

import com.invoiceapp.dao.CustomerDao;
import com.invoiceapp.dao.InvoiceDao;
import com.invoiceapp.models.Customer;
import com.invoiceapp.models.Invoice;
import javafx.event.ActionEvent;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.stage.Stage;

import java.time.LocalDate;

public class InvoiceFormController {

    @FXML
    private Label titleLabel;

    @FXML
    private TextField invoiceNumberField;

    @FXML
    private TextField customerNameField;

    @FXML
    private TextField customerPhoneField;

    @FXML
    private TextField customerEmailField;

    @FXML
    private TextField amountField;

    @FXML
    private DatePicker issuedDatePicker;

    @FXML
    private DatePicker dueDatePicker;

    @FXML
    private Label errorLabel;

    private CustomerDao customerDao = new CustomerDao();
    private InvoiceDao invoiceDao = new InvoiceDao();
    private InvoicesController parentController;
    private Invoice editInvoice;

    public void setParentController(InvoicesController parentController) {
        this.parentController = parentController;
    }

    @FXML
    public void initialize() {
        issuedDatePicker.setValue(LocalDate.now());
    }

    public void setInvoiceForEdit(Invoice invoice) {
        this.editInvoice = invoice;
        if (titleLabel != null) {
            titleLabel.setText("Edit Invoice");
        }
        
        invoiceNumberField.setText(invoice.getInvoiceNumber());
        amountField.setText(String.valueOf(invoice.getAmount()));
        issuedDatePicker.setValue(invoice.getIssuedDate());
        dueDatePicker.setValue(invoice.getDueDate());
        
        // Fetch customer details to populate
        Customer customer = customerDao.getCustomerById(invoice.getCustomerId());
        if (customer != null) {
            customerNameField.setText(customer.getName());
            customerPhoneField.setText(customer.getContact() != null ? customer.getContact() : "");
            customerEmailField.setText(customer.getEmail() != null ? customer.getEmail() : "");
        } else {
            customerNameField.setText(invoice.getCustomerName());
        }
    }

    @FXML
    private void handleSave(ActionEvent event) {
        String invNum = invoiceNumberField.getText().trim();
        String custName = customerNameField.getText().trim();
        String custPhone = customerPhoneField.getText().trim();
        String custEmail = customerEmailField.getText().trim();
        String amountStr = amountField.getText().trim();
        LocalDate issued = issuedDatePicker.getValue();
        LocalDate due = dueDatePicker.getValue();

        if (invNum.isEmpty() || custName.isEmpty() || amountStr.isEmpty() || issued == null || due == null) {
            errorLabel.setText("Please fill out all mandatory fields.");
            return;
        }

        double amount;
        try {
            amount = Double.parseDouble(amountStr);
        } catch (NumberFormatException e) {
            errorLabel.setText("Amount must be a valid number.");
            return;
        }

        if (due.isBefore(issued)) {
            errorLabel.setText("Due date cannot be before issued date.");
            return;
        }

        // Find or create customer
        Customer customer = customerDao.getCustomerByName(custName);
        int customerId;
        if (customer != null) {
            customerId = customer.getId();
            // If contact or email changed, update customer details
            boolean needsUpdate = false;
            if (!custPhone.equals(customer.getContact()) || !custEmail.equals(customer.getEmail())) {
                customer.setContact(custPhone);
                customer.setEmail(custEmail);
                needsUpdate = true;
            }
            if (needsUpdate) {
                customerDao.updateCustomer(customer);
            }
        } else {
            customerId = customerDao.createCustomer(custName, custPhone, custEmail);
            if (customerId == -1) {
                errorLabel.setText("Failed to save customer details.");
                return;
            }
        }

        boolean success;
        if (editInvoice == null) {
            // Create mode
            Invoice newInvoice = new Invoice(0, invNum, customerId, custName, amount, issued, due, "UNPAID");
            if (due.isBefore(LocalDate.now())) {
                newInvoice.setStatus("OVERDUE");
            }
            success = invoiceDao.createInvoice(newInvoice);
        } else {
            // Edit mode
            editInvoice.setInvoiceNumber(invNum);
            editInvoice.setCustomerId(customerId);
            editInvoice.setCustomerName(custName);
            editInvoice.setAmount(amount);
            editInvoice.setIssuedDate(issued);
            editInvoice.setDueDate(due);
            
            // Re-evaluate status based on due date if not paid
            if (!"PAID".equals(editInvoice.getStatus())) {
                if (due.isBefore(LocalDate.now())) {
                    editInvoice.setStatus("OVERDUE");
                } else {
                    editInvoice.setStatus("UNPAID");
                }
            }
            success = invoiceDao.updateInvoice(editInvoice);
        }

        if (success) {
            if (parentController != null) {
                parentController.refreshData();
            }
            closeWindow();
        } else {
            errorLabel.setText("Failed to save invoice. Ensure Invoice # is unique.");
        }
    }

    @FXML
    private void handleCancel(ActionEvent event) {
        closeWindow();
    }

    private void closeWindow() {
        Stage stage = (Stage) invoiceNumberField.getScene().getWindow();
        stage.close();
    }
}
