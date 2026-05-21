package com.finance.model;

import java.time.LocalDate;

public class MmexTransaction {
    private int transactionId;
    private int userId;
    private int accountId;
    private int payeeId;
    private int categoryId;
    private LocalDate date;
    private double amount;
    private String type; // 'Income', 'Expense', 'Transfer'
    private String status; // 'Reconciled', 'Cleared', 'Void'
    private String notes;
    private String currency;

    public MmexTransaction() {}

    public MmexTransaction(int transactionId, int userId, int accountId, int payeeId, int categoryId, LocalDate date, double amount, String type, String status, String notes, String currency) {
        this.transactionId = transactionId;
        this.userId = userId;
        this.accountId = accountId;
        this.payeeId = payeeId;
        this.categoryId = categoryId;
        this.date = date;
        this.amount = amount;
        this.type = type;
        this.status = status;
        this.notes = notes;
        this.currency = currency;
    }

    public int getTransactionId() { return transactionId; }
    public void setTransactionId(int transactionId) { this.transactionId = transactionId; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public int getAccountId() { return accountId; }
    public void setAccountId(int accountId) { this.accountId = accountId; }

    public int getPayeeId() { return payeeId; }
    public void setPayeeId(int payeeId) { this.payeeId = payeeId; }

    public int getCategoryId() { return categoryId; }
    public void setCategoryId(int categoryId) { this.categoryId = categoryId; }

    public LocalDate getDate() { return date; }
    public void setDate(LocalDate date) { this.date = date; }

    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }
}
