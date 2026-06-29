package com.invoiceapp.controllers;

import com.invoiceapp.dao.CustomerDao;
import com.invoiceapp.models.Customer;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;

import java.util.stream.Collectors;

public class CustomersController {

    @FXML
    private Label totalCustomersLabel;

    @FXML
    private TextField searchField;

    @FXML
    private TableView<Customer> customersTable;

    @FXML
    private TableColumn<Customer, String> colName;

    @FXML
    private TableColumn<Customer, String> colContact;

    @FXML
    private TableColumn<Customer, String> colEmail;

    @FXML
    private TableColumn<Customer, Double> colOutstanding;

    @FXML
    private TableColumn<Customer, String> colSegment;

    private ObservableList<Customer> allCustomers = FXCollections.observableArrayList();
    private CustomerDao customerDao = new CustomerDao();

    @FXML
    public void initialize() {
        setupTable();
        refreshData();
    }

    private void setupTable() {
        colName.setCellValueFactory(new PropertyValueFactory<>("name"));
        colContact.setCellValueFactory(new PropertyValueFactory<>("contact"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        colOutstanding.setCellValueFactory(new PropertyValueFactory<>("outstandingAmount"));
        colSegment.setCellValueFactory(new PropertyValueFactory<>("riskSegment"));
    }

    public void refreshData() {
        allCustomers.setAll(customerDao.getAllCustomers());
        customersTable.setItems(allCustomers);
        totalCustomersLabel.setText(String.valueOf(allCustomers.size()));
    }

    @FXML
    private void handleSearch() {
        String query = searchField.getText().toLowerCase();
        if (query.isEmpty()) {
            customersTable.setItems(allCustomers);
        } else {
            ObservableList<Customer> filtered = FXCollections.observableArrayList(
                allCustomers.stream()
                    .filter(c -> c.getName().toLowerCase().contains(query) || c.getEmail().toLowerCase().contains(query))
                    .collect(Collectors.toList())
            );
            customersTable.setItems(filtered);
        }
    }

}
