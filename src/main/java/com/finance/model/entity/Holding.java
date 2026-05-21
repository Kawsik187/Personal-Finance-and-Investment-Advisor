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
 * Holding Entity - Individual investment holdings (stocks, mutual funds, etc.)
 * Maps to 'holdings' table in PostgreSQL database
 */
@Entity
@Table(name = "holdings", indexes = {
    @Index(name = "idx_holdings_user_asset", columnList = "user_id,asset_type"),
    @Index(name = "idx_holdings_symbol", columnList = "asset_symbol")
})
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class Holding {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "holding_id")
    private Long holdingId;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "portfolio_id", nullable = false)
    @JsonIgnore
    private Portfolio portfolio;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    @JsonIgnore
    private UserEntity user;

    @Column(name = "asset_type", length = 50)
    private String assetType; // stock, mutual_fund, etf, bond, fd, nps, ppf, crypto, gold

    @Column(name = "asset_symbol", length = 50)
    private String assetSymbol;

    @Column(name = "asset_name", nullable = false, length = 255)
    private String assetName;

    @Column(name = "asset_isin", length = 50)
    private String assetIsin;

    @Column(name = "quantity", precision = 18, scale = 8)
    private BigDecimal quantity;

    @Column(name = "average_buy_price", precision = 15, scale = 2)
    private BigDecimal averageBuyPrice;

    @Column(name = "current_price", precision = 15, scale = 2)
    private BigDecimal currentPrice;

    @Column(name = "invested_amount", precision = 18, scale = 2)
    private BigDecimal investedAmount;

    @Column(name = "current_value", precision = 18, scale = 2)
    private BigDecimal currentValue;

    @Column(name = "unrealized_gain_loss", precision = 18, scale = 2)
    private BigDecimal unrealizedGainLoss;

    @Column(name = "realized_gain_loss", precision = 18, scale = 2)
    @Builder.Default
    private BigDecimal realizedGainLoss = BigDecimal.ZERO;

    @Column(name = "return_percentage", precision = 8, scale = 4)
    private BigDecimal returnPercentage;

    @Column(name = "buy_date")
    private LocalDate buyDate;

    @Column(name = "maturity_date")
    private LocalDate maturityDate;

    @Column(name = "interest_rate", precision = 8, scale = 4)
    private BigDecimal interestRate;

    @Column(name = "broker_name", length = 100)
    private String brokerName;

    @Column(name = "demat_account", length = 100)
    private String dematAccount;

    @Column(name = "folio_number", length = 100)
    private String folioNumber;

    @Column(name = "is_active")
    @Builder.Default
    private Boolean isActive = true;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // Utility methods
    public void updateCurrentValue() {
        if (quantity != null && currentPrice != null) {
            this.currentValue = quantity.multiply(currentPrice);
        }
    }

    public void updateUnrealizedGainLoss() {
        if (currentValue != null && investedAmount != null) {
            this.unrealizedGainLoss = currentValue.subtract(investedAmount);
        }
    }

    public void updateReturnPercentage() {
        if (investedAmount != null && investedAmount.compareTo(BigDecimal.ZERO) > 0) {
            this.returnPercentage = unrealizedGainLoss
                .divide(investedAmount, 4, RoundingMode.HALF_UP)
                .multiply(new BigDecimal("100"));
        }
    }

    public void recalculateMetrics() {
        updateCurrentValue();
        updateUnrealizedGainLoss();
        updateReturnPercentage();
    }

    public BigDecimal getDayChange() {
        // This would be calculated by comparing with previous day's price
        // Implementation depends on having historical data
        return BigDecimal.ZERO;
    }
}
