package com.finance.model;

import java.time.LocalDate;

public class Income extends Transaction {
    private String source;
    private String incomeType; // e.g., Salary, Business, Gift

    public Income(int transactionId, int userId, LocalDate date, double amount, String description, String source, String incomeType) {
        super(transactionId, userId, date, amount, description);
        this.source = source;
        this.incomeType = incomeType;
    }
    
    public Income(int userId, LocalDate date, double amount, String description, String source, String incomeType) {
        super(userId, date, amount, description);
        this.source = source;
        this.incomeType = incomeType;
    }

    public String getSource() { return source; }
    public void setSource(String source) { this.source = source; }

    public String getIncomeType() { return incomeType; }
    public void setIncomeType(String incomeType) { this.incomeType = incomeType; }
}
