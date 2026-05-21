package com.finance.model.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;

/**
 * Budget Category Entity - Category-wise budget allocation
 * Maps to 'budget_categories' table in PostgreSQL database
 */
@Entity
@Table(name = "budget_categories")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class BudgetCategory {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "budget_category_id")
    private Long budgetCategoryId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "budget_id", nullable = false)
    private BudgetEntity budget;

    @Column(name = "category", nullable = false, length = 100)
    private String category;

    @Column(name = "allocated_amount", nullable = false, precision = 15, scale = 2)
    private BigDecimal allocatedAmount;

    @Column(name = "spent_amount", precision = 15, scale = 2)
    @Builder.Default
    private BigDecimal spentAmount = BigDecimal.ZERO;

    @Column(name = "percentage_of_total", precision = 5, scale = 2)
    private BigDecimal percentageOfTotal;

    @Column(name = "alert_threshold", precision = 5, scale = 2)
    @Builder.Default
    private BigDecimal alertThreshold = new BigDecimal("80");

    @Column(name = "alert_enabled")
    @Builder.Default
    private Boolean alertEnabled = true;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // Utility methods
    public BigDecimal getRemainingAmount() {
        return allocatedAmount.subtract(spentAmount);
    }

    public BigDecimal getPercentageUsed() {
        if (allocatedAmount.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }
        return spentAmount.divide(allocatedAmount, 4, RoundingMode.HALF_UP)
                         .multiply(new BigDecimal("100"));
    }

    public boolean isOverBudget() {
        return spentAmount.compareTo(allocatedAmount) > 0;
    }

    public boolean shouldAlert() {
        return alertEnabled && getPercentageUsed().compareTo(alertThreshold) >= 0;
    }

    public String getStatus() {
        BigDecimal percentUsed = getPercentageUsed();
        if (percentUsed.compareTo(new BigDecimal("100")) > 0) {
            return "overspent";
        } else if (percentUsed.compareTo(alertThreshold) >= 0) {
            return "warning";
        } else if (percentUsed.compareTo(new BigDecimal("50")) > 0) {
            return "on_track";
        } else {
            return "under_budget";
        }
    }
}
