package com.invoiceapp.models;

import java.time.LocalDateTime;

public class Customer {
    private int id;
    private String name;
    private String contact;
    private String email;
    private double outstandingAmount;
    private String riskSegment; // PAID, UNPAID, OVERDUE

    public Customer(int id, String name, String contact, String email, double outstandingAmount, String riskSegment) {
        this.id = id;
        this.name = name;
        this.contact = contact;
        this.email = email;
        this.outstandingAmount = outstandingAmount;
        this.riskSegment = riskSegment;
    }

    // Getters and Setters
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getName() { return name; }
    public void setName(String name) { this.name = name; }

    public String getContact() { return contact; }
    public void setContact(String contact) { this.contact = contact; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    public double getOutstandingAmount() { return outstandingAmount; }
    public void setOutstandingAmount(double outstandingAmount) { this.outstandingAmount = outstandingAmount; }

    public String getRiskSegment() { return riskSegment; }
    public void setRiskSegment(String riskSegment) { this.riskSegment = riskSegment; }
}
