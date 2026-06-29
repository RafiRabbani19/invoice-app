package com.invoiceapp.controllers;

import com.invoiceapp.dao.InvoiceDao;
import com.invoiceapp.models.Invoice;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.scene.chart.BarChart;
import javafx.scene.chart.PieChart;
import javafx.scene.chart.XYChart;
import javafx.scene.control.Label;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.cell.PropertyValueFactory;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

public class DashboardController {

    @FXML
    private Label totalOutstandingLabel;

    @FXML
    private Label paidThisMonthLabel;

    @FXML
    private Label collectionRateLabel;

    @FXML
    private BarChart<String, Number> topCustomersChart;

    @FXML
    private PieChart statusPieChart;

    @FXML
    private TableView<DueInvoice> dueInvoicesTable;

    @FXML
    private TableColumn<DueInvoice, String> colCustomer;

    @FXML
    private TableColumn<DueInvoice, String> colInvoiceNum;

    @FXML
    private TableColumn<DueInvoice, String> colDebt;

    @FXML
    private TableColumn<DueInvoice, String> colDueIn;

    private InvoiceDao invoiceDao = new InvoiceDao();

    @FXML
    public void initialize() {
        setupTable();
        refreshDashboard();
    }

    private void setupTable() {
        colCustomer.setCellValueFactory(new PropertyValueFactory<>("customerName"));
        colInvoiceNum.setCellValueFactory(new PropertyValueFactory<>("invoiceNumber"));
        colDebt.setCellValueFactory(new PropertyValueFactory<>("totalDebt"));
        colDueIn.setCellValueFactory(new PropertyValueFactory<>("dueIn"));
    }

    public void refreshDashboard() {
        List<Invoice> invoices = invoiceDao.getAllInvoices();
        
        // Setup Metrics
        double totalOut = invoices.stream().filter(i -> !i.getStatus().equals("PAID")).mapToDouble(Invoice::getAmount).sum();
        double paidMonth = invoices.stream().filter(i -> i.getStatus().equals("PAID") && i.getIssuedDate().getMonth() == LocalDate.now().getMonth()).mapToDouble(Invoice::getAmount).sum();
        
        totalOutstandingLabel.setText(String.format("Rp %,.0f", totalOut));
        paidThisMonthLabel.setText(String.format("Rp %,.0f", paidMonth));

        // Collection Rate (%) = (Paid / Total) * 100
        long totalInvoicesCount = invoices.size();
        long paidCount = invoices.stream().filter(i -> i.getStatus().equals("PAID")).count();
        double collectionRate = totalInvoicesCount > 0 ? (double) paidCount / totalInvoicesCount * 100.0 : 0.0;
        collectionRateLabel.setText(String.format("%.1f%%", collectionRate));

        // Setup Top 5 Customers by Debt (BarChart)
        Map<String, Double> customerDebts = invoices.stream()
                .filter(i -> i.getStatus().equals("UNPAID") || i.getStatus().equals("OVERDUE"))
                .collect(Collectors.groupingBy(
                        Invoice::getCustomerName,
                        Collectors.summingDouble(Invoice::getAmount)
                ));

        List<Map.Entry<String, Double>> topCustomers = customerDebts.entrySet().stream()
                .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
                .limit(5)
                .collect(Collectors.toList());

        topCustomersChart.getData().clear();
        XYChart.Series<String, Number> series = new XYChart.Series<>();
        series.setName("Debt Amount");
        for (Map.Entry<String, Double> entry : topCustomers) {
            series.getData().add(new XYChart.Data<>(entry.getKey(), entry.getValue()));
        }
        topCustomersChart.getData().add(series);

        // Setup PieChart
        statusPieChart.getData().clear();
        long unpaidCount = invoices.stream().filter(i -> i.getStatus().equals("UNPAID")).count();
        long overdueCount = invoices.stream().filter(i -> i.getStatus().equals("OVERDUE")).count();
        
        ObservableList<PieChart.Data> pieChartData = FXCollections.observableArrayList(
                new PieChart.Data("Paid", paidCount),
                new PieChart.Data("Unpaid", unpaidCount),
                new PieChart.Data("Overdue", overdueCount)
        );
        statusPieChart.setData(pieChartData);

        // Apply custom colors to PieChart slices using JavaFX properties
        applyPieChartColors(pieChartData);

        // Setup Due Invoices Table
        ObservableList<DueInvoice> dueInvoices = FXCollections.observableArrayList(
            invoices.stream()
                .filter(i -> !i.getStatus().equals("PAID"))
                .map(i -> new DueInvoice(i.getCustomerName(), i.getInvoiceNumber(), String.format("Rp %,.0f", i.getAmount()), i.getDueDate().toString()))
                .collect(Collectors.toList())
        );
        dueInvoicesTable.setItems(dueInvoices);
    }

    private void applyPieChartColors(ObservableList<PieChart.Data> pieChartData) {
        for (PieChart.Data data : pieChartData) {
            String color;
            switch (data.getName()) {
                case "Paid":
                    color = "#2ecc71"; // Green
                    break;
                case "Unpaid":
                    color = "#f1c40f"; // Yellow
                    break;
                case "Overdue":
                    color = "#e74c3c"; // Red
                    break;
                default:
                    color = "#95a5a6";
            }
            final String finalColor = color;
            data.nodeProperty().addListener((observable, oldNode, newNode) -> {
                if (newNode != null) {
                    newNode.setStyle("-fx-pie-color: " + finalColor + ";");
                }
            });
            if (data.getNode() != null) {
                data.getNode().setStyle("-fx-pie-color: " + finalColor + ";");
            }
        }
    }

    // Helper class for TableView
    public static class DueInvoice {
        private String customerName;
        private String invoiceNumber;
        private String totalDebt;
        private String dueIn;

        public DueInvoice(String customerName, String invoiceNumber, String totalDebt, String dueIn) {
            this.customerName = customerName;
            this.invoiceNumber = invoiceNumber;
            this.totalDebt = totalDebt;
            this.dueIn = dueIn;
        }

        public String getCustomerName() { return customerName; }
        public String getInvoiceNumber() { return invoiceNumber; }
        public String getTotalDebt() { return totalDebt; }
        public String getDueIn() { return dueIn; }
    }
}
