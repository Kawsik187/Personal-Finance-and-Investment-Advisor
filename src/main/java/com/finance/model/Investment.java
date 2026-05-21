package com.finance.model;

import java.time.LocalDate;

public class Investment {
    private int investmentId;
    private int userId;
    private String type; // Stock, FD, Mutual Fund
    private double amount;
    private LocalDate startDate;
    private String riskLevel; // Low, Medium, High
    private double expectedReturnRate; // Percentage

    public Investment(int investmentId, int userId, String type, double amount, LocalDate startDate, String riskLevel,
            double expectedReturnRate) {
        this.investmentId = investmentId;
        this.userId = userId;
        this.type = type;
        this.amount = amount;
        this.startDate = startDate;
        this.riskLevel = riskLevel;
        this.expectedReturnRate = expectedReturnRate;
    }

    public Investment(int userId, String type, double amount, LocalDate startDate, String riskLevel,
            double expectedReturnRate) {
        this.userId = userId;
        this.type = type;
        this.amount = amount;
        this.startDate = startDate;
        this.riskLevel = riskLevel;
        this.expectedReturnRate = expectedReturnRate;
    }

    public int getInvestmentId() {
        return investmentId;
    }

    public void setInvestmentId(int investmentId) {
        this.investmentId = investmentId;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getType() {
        return type;
    }

    public void setType(String type) {
        this.type = type;
    }

    public double getAmount() {
        return amount;
    }

    public void setAmount(double amount) {
        this.amount = amount;
    }

    public LocalDate getStartDate() {
        return startDate;
    }

    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }

    public String getRiskLevel() {
        return riskLevel;
    }

    public void setRiskLevel(String riskLevel) {
        this.riskLevel = riskLevel;
    }

    public double getExpectedReturnRate() {
        return expectedReturnRate;
    }

    public void setExpectedReturnRate(double expectedReturnRate) {
        this.expectedReturnRate = expectedReturnRate;
    }

    public double calculateExpectedReturnAmount() {
        return amount + (amount * expectedReturnRate / 100);
    }
}
