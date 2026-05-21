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
import java.util.Set;

/**
 * Portfolio Entity - Investment portfolio Management
 * Maps to 'portfolios' table in PostgreSQL database
 */
@Entity
@Table(name = "portfolios")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Portfolio {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "portfolio_id")
    private Long portfolioId;

    public Long getId() { return portfolioId; }
    public void setId(Long id) { this.portfolioId = id; }

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    @JsonIgnore
    private UserEntity user;

    @Column(name = "portfolio_name", nullable = false, length = 255)
    private String portfolioName;

    @Column(name = "portfolio_type", length = 50)
    private String portfolioType; // retirement, education, wealth, custom

    @Column(name = "target_amount", precision = 18, scale = 2)
    private BigDecimal targetAmount;

    @Column(name = "target_date")
    private LocalDate targetDate;

    @Column(name = "risk_level", length = 20)
    private String riskLevel; // conservative, moderate, aggressive

    @Column(name = "current_value", precision = 18, scale = 2)
    @Builder.Default
    private BigDecimal currentValue = BigDecimal.ZERO;

    @Column(name = "invested_amount", precision = 18, scale = 2)
    @Builder.Default
    private BigDecimal investedAmount = BigDecimal.ZERO;

    @Column(name = "returns_amount", precision = 18, scale = 2)
    @Builder.Default
    private BigDecimal returnsAmount = BigDecimal.ZERO;

    @Column(name = "xirr", precision = 8, scale = 4)
    private BigDecimal xirr;

    @Column(name = "is_active")
    @Builder.Default
    private Boolean isActive = true;

    @OneToMany(mappedBy = "portfolio", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private Set<Holding> holdings;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // Utility methods
    public BigDecimal getReturnPercentage() {
        if (investedAmount.compareTo(BigDecimal.ZERO) == 0) {
            return BigDecimal.ZERO;
        }
        return returnsAmount.divide(investedAmount, 4, RoundingMode.HALF_UP)
                           .multiply(new BigDecimal("100"));
    }

    public void updateValues() {
        this.returnsAmount = currentValue.subtract(investedAmount);
    }

}
