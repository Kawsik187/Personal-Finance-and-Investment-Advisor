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
@Table(name = "financial_goals")
public class Goal {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private UserEntity user;
    
    @Column(name = "goal_name", nullable = false)
    private String goalName;
    
    @Column(name = "goal_type", nullable = false, length = 50)
    private String goalType; // RETIREMENT, HOUSE, EDUCATION, VACATION, EMERGENCY_FUND, etc.
    
    @Column(name = "target_amount", nullable = false, precision = 18, scale = 2)
    private BigDecimal targetAmount;
    
    @Column(name = "current_amount", precision = 18, scale = 2)
    private BigDecimal currentAmount = BigDecimal.ZERO;
    
    @Column(name = "target_date", nullable = false)
    private LocalDate targetDate;
    
    @Column(name = "monthly_contribution", precision = 18, scale = 2)
    private BigDecimal monthlyContribution;
    
    @Column(name = "required_monthly_savings", precision = 18, scale = 2)
    private BigDecimal requiredMonthlySavings;
    
    @Column(name = "progress_percentage", precision = 5, scale = 2)
    private BigDecimal progressPercentage = BigDecimal.ZERO;
    
    @Column(name = "priority", length = 20)
    private String priority; // HIGH, MEDIUM, LOW
    
    @Column(name = "is_achieved")
    private Boolean isAchieved = false;
    
    @Column(name = "achieved_date")
    private LocalDate achievedDate;
    
    @Column(name = "is_active")
    private Boolean isActive = true;
    
    @Column(name = "ai_recommended_strategy", columnDefinition = "TEXT")
    private String aiRecommendedStrategy;
    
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
        calculateProgress();
        if (isActive == null) {
            isActive = true;
        }
        if (isAchieved == null) {
            isAchieved = false;
        }
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
        calculateProgress();
        
        // Check if goal is achieved
        if (currentAmount != null && targetAmount != null && 
            currentAmount.compareTo(targetAmount) >= 0 && !isAchieved) {
            isAchieved = true;
            achievedDate = LocalDate.now();
        }
    }
    
    private void calculateProgress() {
        if (targetAmount != null && targetAmount.compareTo(BigDecimal.ZERO) > 0 && currentAmount != null) {
            progressPercentage = currentAmount.divide(targetAmount, 4, java.math.RoundingMode.HALF_UP)
                    .multiply(new BigDecimal("100"));
            
            // Cap at 100%
            if (progressPercentage.compareTo(new BigDecimal("100")) > 0) {
                progressPercentage = new BigDecimal("100");
            }
        }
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
    
    public String getGoalName() {
        return goalName;
    }
    
    public void setGoalName(String goalName) {
        this.goalName = goalName;
    }
    
    public String getGoalType() {
        return goalType;
    }
    
    public void setGoalType(String goalType) {
        this.goalType = goalType;
    }
    
    public BigDecimal getTargetAmount() {
        return targetAmount;
    }
    
    public void setTargetAmount(BigDecimal targetAmount) {
        this.targetAmount = targetAmount;
    }
    
    public BigDecimal getCurrentAmount() {
        return currentAmount;
    }
    
    public void setCurrentAmount(BigDecimal currentAmount) {
        this.currentAmount = currentAmount;
    }
    
    public LocalDate getTargetDate() {
        return targetDate;
    }
    
    public void setTargetDate(LocalDate targetDate) {
        this.targetDate = targetDate;
    }
    
    public BigDecimal getMonthlyContribution() {
        return monthlyContribution;
    }
    
    public void setMonthlyContribution(BigDecimal monthlyContribution) {
        this.monthlyContribution = monthlyContribution;
    }
    
    public BigDecimal getRequiredMonthlySavings() {
        return requiredMonthlySavings;
    }
    
    public void setRequiredMonthlySavings(BigDecimal requiredMonthlySavings) {
        this.requiredMonthlySavings = requiredMonthlySavings;
    }
    
    public BigDecimal getProgressPercentage() {
        return progressPercentage;
    }
    
    public void setProgressPercentage(BigDecimal progressPercentage) {
        this.progressPercentage = progressPercentage;
    }
    
    public String getPriority() {
        return priority;
    }
    
    public void setPriority(String priority) {
        this.priority = priority;
    }
    
    public Boolean getIsAchieved() {
        return isAchieved;
    }
    
    public void setIsAchieved(Boolean isAchieved) {
        this.isAchieved = isAchieved;
    }
    
    public LocalDate getAchievedDate() {
        return achievedDate;
    }
    
    public void setAchievedDate(LocalDate achievedDate) {
        this.achievedDate = achievedDate;
    }
    
    public Boolean getIsActive() {
        return isActive;
    }
    
    public void setIsActive(Boolean isActive) {
        this.isActive = isActive;
    }
    
    public String getAiRecommendedStrategy() {
        return aiRecommendedStrategy;
    }
    
    public void setAiRecommendedStrategy(String aiRecommendedStrategy) {
        this.aiRecommendedStrategy = aiRecommendedStrategy;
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
