package com.finance.model;

import java.time.LocalDate;

public class Expense extends Transaction {
    private String category; // e.g., Food, Travel
    private String paymentMode; // e.g., Cash, Card, UPI

    public Expense(int transactionId, int userId, LocalDate date, double amount, String description, String category, String paymentMode) {
        super(transactionId, userId, date, amount, description);
        this.category = category;
        this.paymentMode = paymentMode;
    }

    public Expense(int userId, LocalDate date, double amount, String description, String category, String paymentMode) {
        super(userId, date, amount, description);
        this.category = category;
        this.paymentMode = paymentMode;
    }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getPaymentMode() { return paymentMode; }
    public void setPaymentMode(String paymentMode) { this.paymentMode = paymentMode; }
}
