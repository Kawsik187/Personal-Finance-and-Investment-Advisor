package com.finance.model.entity;

import jakarta.persistence.*;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * User Profile Entity - Extended user information
 * Maps to 'user_profiles' table in PostgreSQL database
 */
@Entity
@Table(name = "user_profiles")
@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class UserProfile {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "profile_id")
    private Long profileId;

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "user_id", nullable = false)
    private UserEntity user;

    @Column(name = "occupation", length = 100)
    private String occupation;

    @Column(name = "employer", length = 200)
    private String employer;

    @Column(name = "annual_income", precision = 15, scale = 2)
    private BigDecimal annualIncome;

    @Column(name = "marital_status", length = 20)
    private String maritalStatus;

    @Builder.Default
    @Column(name = "dependents")
    private Integer dependents = 0;

    @Column(name = "education_level", length = 50)
    private String educationLevel;

    @Column(name = "risk_tolerance_score")
    private Integer riskToleranceScore; // 0-100

    @Column(name = "financial_goals", columnDefinition = "text[]")
    private String[] financialGoals;

    @CreationTimestamp
    @Column(name = "created_at", updatable = false)
    private LocalDateTime createdAt;

    @UpdateTimestamp
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    // Utility methods
    public String getRiskCategory() {
        if (riskToleranceScore == null) return "Not Assessed";
        if (riskToleranceScore <= 30) return "Conservative";
        if (riskToleranceScore <= 45) return "Moderate Conservative";
        if (riskToleranceScore <= 60) return "Moderate";
        if (riskToleranceScore <= 75) return "Moderate Aggressive";
        return "Aggressive";
    }
}
