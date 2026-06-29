package com.invoiceapp.controllers;

import com.invoiceapp.dao.InvoiceDao;
import com.invoiceapp.models.Invoice;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.io.IOException;
import java.time.LocalDate;
import java.util.stream.Collectors;

public class InvoicesController {

    @FXML private Label totalInvoicesLabel;
    @FXML private Label paidInvoicesLabel;
    @FXML private Label unpaidInvoicesLabel;
    @FXML private Label overdueInvoicesLabel;
    @FXML private TextField searchField;
    @FXML private ComboBox<String> statusFilter;
    @FXML private DatePicker startDateFilter;
    @FXML private DatePicker endDateFilter;
    @FXML private TableView<Invoice> invoicesTable;
    @FXML private TableColumn<Invoice, String> colInvoiceNum;
    @FXML private TableColumn<Invoice, String> colCustomer;
    @FXML private TableColumn<Invoice, LocalDate> colIssued;
    @FXML private TableColumn<Invoice, LocalDate> colDue;
    @FXML private TableColumn<Invoice, String> colStatus;
    @FXML private TableColumn<Invoice, Double> colAmount;

    private ObservableList<Invoice> allInvoices = FXCollections.observableArrayList();
    private InvoiceDao invoiceDao = new InvoiceDao();

    @FXML
    public void initialize() {
        statusFilter.setItems(FXCollections.observableArrayList("All Statuses", "PAID", "UNPAID", "OVERDUE"));
        statusFilter.setValue("All Statuses");

        setupTable();
        refreshData();
    }

    private void setupTable() {
        colInvoiceNum.setCellValueFactory(new PropertyValueFactory<>("invoiceNumber"));
        colCustomer.setCellValueFactory(new PropertyValueFactory<>("customerName"));
        colIssued.setCellValueFactory(new PropertyValueFactory<>("issuedDate"));
        colDue.setCellValueFactory(new PropertyValueFactory<>("dueDate"));
        colStatus.setCellValueFactory(new PropertyValueFactory<>("status"));
        colAmount.setCellValueFactory(new PropertyValueFactory<>("amount"));
    }

    public void refreshData() {
        allInvoices.setAll(invoiceDao.getAllInvoices());
        invoicesTable.setItems(allInvoices);
        updateMetrics();
    }

    private void updateMetrics() {
        totalInvoicesLabel.setText(String.valueOf(allInvoices.size()));
        long paid = allInvoices.stream().filter(i -> "PAID".equals(i.getStatus())).count();
        long unpaid = allInvoices.stream().filter(i -> "UNPAID".equals(i.getStatus())).count();
        long overdue = allInvoices.stream().filter(i -> "OVERDUE".equals(i.getStatus())).count();

        paidInvoicesLabel.setText(String.valueOf(paid));
        unpaidInvoicesLabel.setText(String.valueOf(unpaid));
        overdueInvoicesLabel.setText(String.valueOf(overdue));
    }

    @FXML
    private void handleApplyFilters() {
        String query = searchField.getText().toLowerCase();
        String status = statusFilter.getValue();
        LocalDate start = startDateFilter.getValue();
        LocalDate end = endDateFilter.getValue();

        ObservableList<Invoice> filtered = FXCollections.observableArrayList(
            allInvoices.stream()
                .filter(i -> query.isEmpty() || i.getInvoiceNumber().toLowerCase().contains(query) || i.getCustomerName().toLowerCase().contains(query))
                .filter(i -> "All Statuses".equals(status) || i.getStatus().equals(status))
                .filter(i -> start == null || !i.getIssuedDate().isBefore(start))
                .filter(i -> end == null || !i.getIssuedDate().isAfter(end))
                .collect(Collectors.toList())
        );
        invoicesTable.setItems(filtered);
    }

    @FXML
    private void handleClearFilters() {
        searchField.clear();
        statusFilter.setValue("All Statuses");
        startDateFilter.setValue(null);
        endDateFilter.setValue(null);
        invoicesTable.setItems(allInvoices);
    }

    @FXML
    private void handleNewInvoice() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/invoiceapp/views/InvoiceForm.fxml"));
            Parent root = loader.load();

            InvoiceFormController controller = loader.getController();
            controller.setParentController(this);

            Stage stage = new Stage();
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setTitle("New Invoice");
            stage.setScene(new Scene(root));
            stage.showAndWait();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleEditInvoice() {
        Invoice selected = invoicesTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showNoSelectionAlert();
            return;
        }
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("/com/invoiceapp/views/InvoiceForm.fxml"));
            Parent root = loader.load();

            InvoiceFormController controller = loader.getController();
            controller.setParentController(this);
            controller.setInvoiceForEdit(selected);

            Stage stage = new Stage();
            stage.initModality(Modality.APPLICATION_MODAL);
            stage.setTitle("Edit Invoice");
            stage.setScene(new Scene(root));
            stage.showAndWait();
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void handleMarkPaid() {
        Invoice selected = invoicesTable.getSelectionModel().getSelectedItem();
        if (selected == null) {
            showNoSelectionAlert();
            return;
        }
        
        if (invoiceDao.updateInvoiceStatus(selected.getId(), "PAID")) {
            refreshData();
        } else {
            System.err.println("Failed to update status.");
        }
    }

    private void showNoSelectionAlert() {
        Alert alert = new Alert(Alert.AlertType.WARNING);
        alert.setTitle("Warning");
        alert.setHeaderText(null);
        alert.setContentText("Please select an invoice from the table.");
        alert.showAndWait();
    }
}
