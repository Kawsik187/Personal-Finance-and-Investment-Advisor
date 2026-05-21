package com.finance.model.entity;



import jakarta.persistence.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;
import lombok.Builder;


@Entity
@Table(name = "investments")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Investment {
    
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    @com.fasterxml.jackson.annotation.JsonIgnore
    private UserEntity user;
    
    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "portfolio_id")
    @com.fasterxml.jackson.annotation.JsonIgnore
    private Portfolio portfolio;
    
    @Column(name = "investment_type", nullable = false, length = 50)
    private String investmentType; // STOCKS, MUTUAL_FUNDS, GOLD, SILVER, etc.

    @Column(name = "investment_plan", length = 50)
    private String investmentPlan; // SIP, ONE_TIME
    @Column(name = "asset_class", length = 50)
    private String assetClass; // EQUITY, DEBT, etc.

    @Column(name = "currency", length = 3)
    @Builder.Default
    private String currency = "USD";

    @Column(name = "asset_name", nullable = false)
    private String assetName;
    
    @Column(name = "symbol")
    private String symbol;
    
    @Column(name = "quantity", precision = 18, scale = 8)
    private BigDecimal quantity;
    
    @Column(name = "purchase_price", precision = 18, scale = 2)
    private BigDecimal purchasePrice;
    
    @Column(name = "current_price", precision = 18, scale = 2)
    private BigDecimal currentPrice;
    
    @Column(name = "purchase_date")
    private LocalDate purchaseDate;
    
    @Column(name = "total_invested", precision = 18, scale = 2)
    private BigDecimal totalInvested;
    
    @Column(name = "current_value", precision = 18, scale = 2)
    private BigDecimal currentValue;
    
    @Column(name = "profit_loss", precision = 18, scale = 2)
    private BigDecimal profitLoss;
    
    @Column(name = "profit_loss_percentage", precision = 10, scale = 2)
    private BigDecimal profitLossPercentage;
    
    @Column(name = "maturity_date")
    private LocalDate maturityDate;
    
    @Column(name = "interest_rate", precision = 10, scale = 4)
    private BigDecimal interestRate;
    
    @Column(name = "risk_score", precision = 5, scale = 2)
    private BigDecimal riskScore;
    
    @Column(name = "notes", columnDefinition = "TEXT")
    private String notes;
    
    @Column(name = "is_active")
    @Builder.Default
    private Boolean isActive = true;
    
    @Column(name = "created_at", nullable = false, updatable = false)
    private LocalDateTime createdAt;
    
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;
    
    @PrePersist
    protected void onCreate() {
        createdAt = LocalDateTime.now();
        updatedAt = LocalDateTime.now();
        if (isActive == null) {
            isActive = true;
        }
        calculateProfitLoss();
    }
    
    @PreUpdate
    protected void onUpdate() {
        updatedAt = LocalDateTime.now();
        calculateProfitLoss();
    }
    
    private void calculateProfitLoss() {
        if (currentValue != null && totalInvested != null && totalInvested.compareTo(BigDecimal.ZERO) > 0) {
            profitLoss = currentValue.subtract(totalInvested);
            profitLossPercentage = profitLoss.divide(totalInvested, 4, RoundingMode.HALF_UP)
                    .multiply(new BigDecimal("100"));
        }
    }
}
