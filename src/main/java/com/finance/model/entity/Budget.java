package com.finance.model.entity;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.PrePersist;
import jakarta.persistence.PreUpdate;
import jakarta.persistence.Table;

@Entity
@Table(name = "budgets")
public class Budget {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private UserEntity user;
    
    @Column(name = "budget_name", nullable = false)
    private String budgetName;
    
    @Column(name = "category", nullable = false)
    private String category;
    
    @Column(name = "amount", nullable = false, precision = 18, scale = 2)
    private BigDecimal amount;
    
    @Column(name = "spent_amount", precision = 18, scale = 2)
    private BigDecimal spentAmount = BigDecimal.ZERO;
    
    @Column(name = "remaining_amount", precision = 18, scale = 2)
    private BigDecimal remainingAmount;
    
    @Column(name = "budget_period", nullable = false, length = 20)
    private String budgetPeriod; // MONTHLY, WEEKLY, YEARLY, CUSTOM
    
    @Column(name = "start_date", nullable = false)
    private LocalDate startDate;
    
    @Column(name = "end_date", nullable = false)
    private LocalDate endDate;
    
    @Column(name = "alert_threshold_percentage", precision = 5, scale = 2)
    private BigDecimal alertThresholdPercentage = new BigDecimal("80.00");
    
    @Column(name = "alert_enabled")
    private Boolean alertEnabled = true;
    
    @Column(name = "is_active")
    private Boolean isActive = true;
    
    @Column(name = "rollover_enabled")
    private Boolean rolloverEnabled = false;
    
    @Column(name = "ai_suggested")
    private Boolean aiSuggested = false;
    
    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;
    
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        calculateRemainingAmount();
        if (isActive == null) {
            isActive = true;
        }
        if (alertEnabled == null) {
            alertEnabled = true;
        }
        if (rolloverEnabled == null) {
            rolloverEnabled = false;
        }
        if (aiSuggested == null) {
            aiSuggested = false;
        }
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
        calculateRemainingAmount();
    }
    
    private void calculateRemainingAmount() {
        if (amount != null && spentAmount != null) {
            remainingAmount = amount.subtract(spentAmount);
        }
    }
    
    public boolean isOverBudget() {
        return spentAmount != null && amount != null && spentAmount.compareTo(amount) > 0;
    }
    
    public BigDecimal getUsagePercentage() {
        if (amount != null && amount.compareTo(BigDecimal.ZERO) > 0 && spentAmount != null) {
            return spentAmount.divide(amount, 4, java.math.RoundingMode.HALF_UP)
                    .multiply(new BigDecimal("100"));
        }
        return BigDecimal.ZERO;
    }
    
    // Getters and Setters
    public Long getId() {
        return id;
    }
    
    public void setId(Long id) {
        this.id = id;
    }
    
    public UserEntity getUser() {
        return user;
    }
    
    public void setUser(UserEntity user) {
        this.user = user;
    }
    
    public String getBudgetName() {
        return budgetName;
    }
    
    public void setBudgetName(String budgetName) {
        this.budgetName = budgetName;
    }
    
    public String getCategory() {
        return category;
    }
    
    public void setCategory(String category) {
        this.category = category;
    }
    
    public BigDecimal getAmount() {
        return amount;
    }
    
    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }
    
    public BigDecimal getSpentAmount() {
        return spentAmount;
    }
    
    public void setSpentAmount(BigDecimal spentAmount) {
        this.spentAmount = spentAmount;
    }
    
    public BigDecimal getRemainingAmount() {
        return remainingAmount;
    }
    
    public void setRemainingAmount(BigDecimal remainingAmount) {
        this.remainingAmount = remainingAmount;
    }
    
    public String getBudgetPeriod() {
        return budgetPeriod;
    }
    
    public void setBudgetPeriod(String budgetPeriod) {
        this.budgetPeriod = budgetPeriod;
    }
    
    public LocalDate getStartDate() {
        return startDate;
    }
    
    public void setStartDate(LocalDate startDate) {
        this.startDate = startDate;
    }
    
    public LocalDate getEndDate() {
        return endDate;
    }
    
    public void setEndDate(LocalDate endDate) {
        this.endDate = endDate;
    }
    
    public BigDecimal getAlertThresholdPercentage() {
        return alertThresholdPercentage;
    }
    
    public void setAlertThresholdPercentage(BigDecimal alertThresholdPercentage) {
        this.alertThresholdPercentage = alertThresholdPercentage;
    }
    
    public Boolean getAlertEnabled() {
        return alertEnabled;
    }
    
    public void setAlertEnabled(Boolean alertEnabled) {
        this.alertEnabled = alertEnabled;
    }
    
    public Boolean getIsActive() {
        return isActive;
    }
    
    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }
    
    public Boolean getRolloverEnabled() {
        return rolloverEnabled;
    }
    
    public void setRolloverEnabled(Boolean rolloverEnabled) {
        this.rolloverEnabled = rolloverEnabled;
    }
    
    public Boolean getAiSuggested() {
        return aiSuggested;
    }
    
    public void setAiSuggested(Boolean aiSuggested) {
        this.aiSuggested = aiSuggested;
    }
    
    public String getNotes() {
        return notes;
    }
    
    public void setNotes(String notes) {
        this.notes = notes;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
    
    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}
