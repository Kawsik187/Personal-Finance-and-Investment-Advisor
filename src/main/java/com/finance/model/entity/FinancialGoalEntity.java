package com.finance.model.entity;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * Financial Goal Entity - User's financial goals/targets
 * Maps to 'financial_goals' table in PostgreSQL database
 */
@Entity
@Table(name = "financial_goals")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class FinancialGoalEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "goal_id")
    private Long goalId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    @JsonIgnore
    private UserEntity user;

    @Column(name = "goal_name", nullable = false, length = 255)
    private String goalName;

    @Column(name = "goal_type", length = 50)
    private String goalType; // retirement, education, house, vacation, emergency_fund, custom

    @Column(name = "target_amount", nullable = false, precision = 18, scale = 2)
    private BigDecimal targetAmount;

    @Column(name = "current_amount", precision = 18, scale = 2)
    @Builder.Default
    private BigDecimal currentAmount = BigDecimal.ZERO;

    @Column(name = "target_date", nullable = false)
    private LocalDate targetDate;

    @Column(name = "priority")
    private Integer priority; // 1-5

    @Column(name = "risk_tolerance", length = 20)
    private String riskTolerance;

    @Column(name = "recommended_allocation", columnDefinition = "jsonb")
    private String recommendedAllocation;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "linked_portfolio_id")
    private Portfolio linkedPortfolio;

    @Column(name = "monthly_contribution", precision = 15, scale = 2)
    private BigDecimal monthlyContribution;

    @Column(name = "progress_percentage", precision = 5, scale = 2)
    private BigDecimal progressPercentage;

    @Column(name = "probability_of_success", precision = 5, scale = 2)
    private BigDecimal probabilityOfSuccess;

    @Column(name = "status", length = 20)
    @Builder.Default
    private String status = "active"; // active, achieved, abandoned

    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // Utility methods
    public BigDecimal getGapAmount() {
        return targetAmount.subtract(currentAmount);
    }

    public long getMonthsRemaining() {
        return java.time.temporal.ChronoUnit.MONTHS.between(LocalDate.now(), targetDate);
    }

    public void updateProgress() {
        if (targetAmount.compareTo(BigDecimal.ZERO) > 0) {
            this.progressPercentage = currentAmount
                .divide(targetAmount, 4, RoundingMode.HALF_UP)
                .multiply(new BigDecimal("100"));
        }
    }

    public boolean isAchieved() {
        return currentAmount.compareTo(targetAmount) >= 0;
    }

    public BigDecimal getRequiredMonthlyContribution(BigDecimal expectedReturn) {
        // Simplified calculation - in production, use proper financial formulas
        long months = getMonthsRemaining();
        if (months <= 0) return BigDecimal.ZERO;
        
        BigDecimal gap = getGapAmount();
        return gap.divide(new BigDecimal(months), 2, RoundingMode.HALF_UP);
    }
}
