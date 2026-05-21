package com.finance.model;

import java.time.LocalDate;

public class ScheduledTransaction {
    private int scheduleId;
    private int userId;
    private int accountId;
    private int payeeId;
    private int categoryId;
    private double amount;
    private String type;
    private String frequency;
    private LocalDate nextDueDate;
    private String currency;

    public ScheduledTransaction() {}

    public ScheduledTransaction(int scheduleId, int userId, int accountId, int payeeId, int categoryId, double amount, String type, String frequency, LocalDate nextDueDate, String currency) {
        this.scheduleId = scheduleId;
        this.userId = userId;
        this.accountId = accountId;
        this.payeeId = payeeId;
        this.categoryId = categoryId;
        this.amount = amount;
        this.type = type;
        this.frequency = frequency;
        this.nextDueDate = nextDueDate;
        this.currency = currency;
    }

    public int getScheduleId() { return scheduleId; }
    public void setScheduleId(int scheduleId) { this.scheduleId = scheduleId; }

    public int getUserId() { return userId; }
    public void setUserId(int userId) { this.userId = userId; }

    public int getAccountId() { return accountId; }
    public void setAccountId(int accountId) { this.accountId = accountId; }

    public int getPayeeId() { return payeeId; }
    public void setPayeeId(int payeeId) { this.payeeId = payeeId; }

    public int getCategoryId() { return categoryId; }
    public void setCategoryId(int categoryId) { this.categoryId = categoryId; }

    public double getAmount() { return amount; }
    public void setAmount(double amount) { this.amount = amount; }

    public String getType() { return type; }
    public void setType(String type) { this.type = type; }

    public String getFrequency() { return frequency; }
    public void setFrequency(String frequency) { this.frequency = frequency; }

    public LocalDate getNextDueDate() { return nextDueDate; }
    public void setNextDueDate(LocalDate nextDueDate) { this.nextDueDate = nextDueDate; }

    public String getCurrency() { return currency; }
    public void setCurrency(String currency) { this.currency = currency; }
}
