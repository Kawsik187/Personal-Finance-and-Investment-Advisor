package com.finance.model;

import java.time.LocalDate;

public abstract class Transaction {
    protected int transactionId;
    protected int userId;
    protected LocalDate date;
    protected double amount;
    protected String description;

    public Transaction(int transactionId, int userId, LocalDate date, double amount, String description) {
        this.transactionId = transactionId;
        this.userId = userId;
        this.date = date;
        this.amount = amount;
        this.description = description;
    }

    public Transaction(int userId, LocalDate date, double amount, String description) {
        this.userId = userId;
        this.date = date;
        this.amount = amount;
        this.description = description;
    }

    public int getTransactionId() { return transactionId; }
    public void setTransactionId(int transactionId) { this.transactionId = transactionId; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }

    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }
}
