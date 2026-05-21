package com.finance.model.entity;

import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;

@Entity
@Table(name = "ai_insights")
public class AIInsight {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private UserEntity user;
    
    @Column(name = "insight_type", nullable = false, length = 50)
    private String insightType; // SPENDING_PATTERN, SAVINGS_OPPORTUNITY, INVESTMENT_ADVICE, BUDGET_ALERT
    
    @Column(name = "title", nullable = false)
    private String title;
    
    @Column(name = "description", nullable = false, columnDefinition = "TEXT")
    private String description;
    
    @Column(name = "category")
    private String category;
    
    @Column(name = "impact_amount", precision = 18, scale = 2)
    private BigDecimal impactAmount;
    
    @Column(name = "confidence_score", precision = 5, scale = 2)
    private BigDecimal confidenceScore; // 0-100
    
    @Column(name = "priority", length = 20)
    private String priority; // HIGH, MEDIUM, LOW
    
    @Column(name = "actionable")
    private Boolean actionable = true;
    
    @Column(name = "action_taken")
    private Boolean actionTaken = false;
    
    @Column(name = "action_taken_at")
    private LocalDateTime actionTakenAt;
    
    @Column(name = "is_dismissed")
    private Boolean isDismissed = false;
    
    @Column(name = "dismissed_at")
    private LocalDateTime dismissedAt;
    
    @Column(name = "recommendation_data", columnDefinition = "TEXT")
    private String recommendationData; // JSON data for complex recommendations
    
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "expires_at")
    private LocalDateTime expiresAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        if (actionable == null) {
            actionable = true;
        }
        if (actionTaken == null) {
            actionTaken = false;
        }
        if (isDismissed == null) {
            isDismissed = false;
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
    
    public String getInsightType() {
        return insightType;
    }
    
    public void setInsightType(String insightType) {
        this.insightType = insightType;
    }
    
    public String getTitle() {
        return title;
    }
    
    public void setTitle(String title) {
        this.title = title;
    }
    
    public String getDescription() {
        return description;
    }
    
    public void setDescription(String description) {
        this.description = description;
    }
    
    public String getCategory() {
        return category;
    }
    
    public void setCategory(String category) {
        this.category = category;
    }
    
    public BigDecimal getImpactAmount() {
        return impactAmount;
    }
    
    public void setImpactAmount(BigDecimal impactAmount) {
        this.impactAmount = impactAmount;
    }
    
    public BigDecimal getConfidenceScore() {
        return confidenceScore;
    }
    
    public void setConfidenceScore(BigDecimal confidenceScore) {
        this.confidenceScore = confidenceScore;
    }
    
    public String getPriority() {
        return priority;
    }
    
    public void setPriority(String priority) {
        this.priority = priority;
    }
    
    public Boolean getActionable() {
        return actionable;
    }
    
    public void setActionable(Boolean actionable) {
        this.actionable = actionable;
    }
    
    public Boolean getActionTaken() {
        return actionTaken;
    }
    
    public void setActionTaken(Boolean actionTaken) {
        this.actionTaken = actionTaken;
    }
    
    public LocalDateTime getActionTakenAt() {
        return actionTakenAt;
    }
    
    public void setActionTakenAt(LocalDateTime actionTakenAt) {
        this.actionTakenAt = actionTakenAt;
    }
    
    public Boolean getIsDismissed() {
        return isDismissed;
    }
    
    public void setIsDismissed(Boolean isDismissed) {
        this.isDismissed = isDismissed;
    }
    
    public LocalDateTime getDismissedAt() {
        return dismissedAt;
    }
    
    public void setDismissedAt(LocalDateTime dismissedAt) {
        this.dismissedAt = dismissedAt;
    }
    
    public String getRecommendationData() {
        return recommendationData;
    }
    
    public void setRecommendationData(String recommendationData) {
        this.recommendationData = recommendationData;
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public LocalDateTime getExpiresAt() {
        return expiresAt;
    }
    
    public void setExpiresAt(LocalDateTime expiresAt) {
        this.expiresAt = expiresAt;
    }
}
