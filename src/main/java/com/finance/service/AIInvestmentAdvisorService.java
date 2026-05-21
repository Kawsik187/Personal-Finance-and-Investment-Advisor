package com.finance.service;

import com.finance.model.entity.Investment;
import com.finance.repository.InvestmentRepository;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

/**
 * AI-powered Investment Advisor Service
 * Provides intelligent investment recommendations, portfolio analysis,
 * and risk assessment
 */
@Service
public class AIInvestmentAdvisorService {

    private static final String AGGRESSIVE = "AGGRESSIVE";
    private static final String MODERATE = "MODERATE";
    private static final String CONSERVATIVE = "CONSERVATIVE";
    private static final String STOCKS = "STOCKS";
    private static final String MUTUAL_FUNDS = "MUTUAL_FUNDS";
    private static final String BONDS = "BONDS";
    private static final String CASH = "CASH";

    private final InvestmentRepository investmentRepository;

    public AIInvestmentAdvisorService(InvestmentRepository investmentRepository) {
        this.investmentRepository = investmentRepository;
    }
    
    /**
     * Analyze user's risk tolerance based on profile and behavior
     */
    public RiskProfile analyzeRiskTolerance(Long userId, UserProfile profile) {
        int riskScore = calculateAgeRisk(profile.getAge())
                + calculateIncomeRisk(profile.getMonthlyIncome())
                + calculateInvestmentRisk(investmentRepository.getTotalInvestedAmount(userId))
                + calculateHorizonRisk(profile.getInvestmentHorizon());

        return new RiskProfile(riskScore, determineRiskCategory(riskScore));
    }
    
    /**
     * Generate portfolio recommendations based on risk profile
     */
        public PortfolioRecommendation generatePortfolioRecommendation(
            RiskProfile riskProfile,
            BigDecimal investmentAmount) {
        
        Map<String, BigDecimal> allocation = new HashMap<>();
        List<String> recommendations = new ArrayList<>();
        
        switch (riskProfile.getRiskCategory()) {
        case AGGRESSIVE:
            allocation.put(STOCKS, new BigDecimal("60"));
            allocation.put(MUTUAL_FUNDS, new BigDecimal("20"));
            allocation.put("CRYPTO", new BigDecimal("10"));
            allocation.put(BONDS, new BigDecimal("5"));
            allocation.put(CASH, new BigDecimal("5"));

            recommendations.add("Consider growth stocks in technology and emerging sectors");
            recommendations.add("Allocate to high-growth mutual funds");
            recommendations.add("Small crypto allocation for high risk-reward");
            recommendations.add("Long-term investment horizon recommended (10+ years)");
            break;
        case MODERATE:
            allocation.put(STOCKS, new BigDecimal("40"));
            allocation.put(MUTUAL_FUNDS, new BigDecimal("30"));
            allocation.put(BONDS, new BigDecimal("15"));
            allocation.put("ETFs", new BigDecimal("10"));
            allocation.put(CASH, new BigDecimal("5"));

            recommendations.add("Balanced mix of growth and value stocks");
            recommendations.add("Diversified mutual funds across sectors");
            recommendations.add("Corporate and government bonds for stability");
            recommendations.add("Medium-term investment horizon (5-10 years)");
            break;
        default:
            allocation.put(BONDS, new BigDecimal("40"));
            allocation.put("FIXED_DEPOSITS", new BigDecimal("30"));
            allocation.put(MUTUAL_FUNDS, new BigDecimal("15"));
            allocation.put(STOCKS, new BigDecimal("10"));
            allocation.put(CASH, new BigDecimal("5"));

            recommendations.add("Focus on capital preservation and stable returns");
            recommendations.add("High allocation to bonds and fixed income");
            recommendations.add("Blue-chip stocks for minimal equity exposure");
            recommendations.add("Short to medium-term investment horizon");
            break;
        }
        
        // Calculate expected returns
        BigDecimal expectedReturn = calculateExpectedReturn(allocation);
        
        return new PortfolioRecommendation(
                riskProfile.getRiskCategory(),
                allocation,
                recommendations,
                expectedReturn,
                investmentAmount
        );
    }
    
    /**
     * Analyze current portfolio diversification
     */
    public DiversificationAnalysis analyzePortfolioDiversification(Long userId) {
        List<Object[]> distribution = investmentRepository.getInvestmentTypeDistribution(userId);
        
        Map<String, BigDecimal> currentAllocation = new HashMap<>();
        BigDecimal totalValue = BigDecimal.ZERO;
        
        for (Object[] item : distribution) {
            String type = (String) item[0];
            BigDecimal value = (BigDecimal) item[1];
            currentAllocation.put(type, value);
            totalValue = totalValue.add(value);
        }
        
        // Calculate concentration risk
        BigDecimal maxConcentration = BigDecimal.ZERO;
        String mostConcentratedAsset = "";
        
        for (Map.Entry<String, BigDecimal> entry : currentAllocation.entrySet()) {
            BigDecimal percentage = entry.getValue()
                    .divide(totalValue, 4, RoundingMode.HALF_UP)
                    .multiply(new BigDecimal("100"));
            
            if (percentage.compareTo(maxConcentration) > 0) {
                maxConcentration = percentage;
                mostConcentratedAsset = entry.getKey();
            }
        }
        
        // Diversification score (0-100)
        int assetTypes = currentAllocation.size();
        BigDecimal diversificationScore;
        
        if (assetTypes >= 6 && maxConcentration.compareTo(new BigDecimal("40")) < 0) {
            diversificationScore = new BigDecimal("90");
        } else if (assetTypes >= 4 && maxConcentration.compareTo(new BigDecimal("50")) < 0) {
            diversificationScore = new BigDecimal("70");
        } else if (assetTypes >= 3) {
            diversificationScore = new BigDecimal("50");
        } else {
            diversificationScore = new BigDecimal("30");
        }
        
        List<String> recommendations = new ArrayList<>();
        if (maxConcentration.compareTo(new BigDecimal("50")) > 0) {
            recommendations.add(String.format(
                    "High concentration in %s (%.2f%%). Consider diversifying.",
                    mostConcentratedAsset,
                    maxConcentration
            ));
        }
        
        if (assetTypes < 4) {
            recommendations.add("Add more asset types to improve diversification");
        }
        
        return new DiversificationAnalysis(
                diversificationScore,
                currentAllocation,
                maxConcentration,
                mostConcentratedAsset,
                recommendations
        );
    }
    
    /**
     * Calculate expected portfolio returns
     */
    private BigDecimal calculateExpectedReturn(Map<String, BigDecimal> allocation) {
        // Historical average returns by asset class (simplified)
        Map<String, BigDecimal> expectedReturns = new HashMap<>();
        expectedReturns.put("STOCKS", new BigDecimal("12"));
        expectedReturns.put("MUTUAL_FUNDS", new BigDecimal("10"));
        expectedReturns.put("BONDS", new BigDecimal("6"));
        expectedReturns.put("ETFs", new BigDecimal("9"));
        expectedReturns.put("CRYPTO", new BigDecimal("15")); // High volatility
        expectedReturns.put("FIXED_DEPOSITS", new BigDecimal("5"));
        expectedReturns.put("CASH", new BigDecimal("3"));
        
        BigDecimal totalReturn = BigDecimal.ZERO;
        
        for (Map.Entry<String, BigDecimal> entry : allocation.entrySet()) {
            String assetType = entry.getKey();
            BigDecimal allocationPercentage = entry.getValue();
            BigDecimal assetReturn = expectedReturns.getOrDefault(assetType, new BigDecimal("7"));
            
            BigDecimal weightedReturn = assetReturn
                    .multiply(allocationPercentage)
                    .divide(new BigDecimal("100"), 2, RoundingMode.HALF_UP);
            
            totalReturn = totalReturn.add(weightedReturn);
        }
        
        return totalReturn;
    }
    
    /**
     * Generate buy/sell signals based on market analysis
     */
    public List<TradingSignal> generateTradingSignals(Long userId) {
        List<TradingSignal> signals = new ArrayList<>();
        
        // Get user's investments
        List<Investment> investments = investmentRepository.findByUser_UserIdAndIsActive(userId, true);
        
        for (Investment investment : investments) {
            String signal = "HOLD";
            String reason = "No significant change detected";
            
            // Profit/Loss based signals
            if (investment.getProfitLossPercentage() != null) {
                BigDecimal profitPercentage = investment.getProfitLossPercentage();
                
                if (profitPercentage.compareTo(new BigDecimal("20")) > 0) {
                    signal = "CONSIDER_SELL";
                    reason = String.format("Strong gains of %.2f%%. Consider booking profits.", profitPercentage);
                } else if (profitPercentage.compareTo(new BigDecimal("-15")) < 0) {
                    signal = "REVIEW";
                    reason = String.format("Loss of %.2f%%. Review investment fundamentals.", profitPercentage.abs());
                } else if (profitPercentage.compareTo(new BigDecimal("5")) > 0 
                        && profitPercentage.compareTo(new BigDecimal("10")) < 0) {
                    signal = "HOLD";
                    reason = "Moderate gains. Hold for better returns.";
                }
            }
            
            signals.add(new TradingSignal(
                    investment.getAssetName(),
                    investment.getInvestmentType(),
                    signal,
                    reason,
                    new BigDecimal("75") // Confidence score
            ));
        }
        
        return signals;
    }

    private int calculateAgeRisk(int age) {
        if (age < 30) {
            return 40;
        }
        if (age < 45) {
            return 25;
        }
        if (age < 60) {
            return 15;
        }
        return 5;
    }

    private int calculateIncomeRisk(BigDecimal monthlyIncome) {
        if (monthlyIncome.compareTo(new BigDecimal("100000")) > 0) {
            return 20;
        }
        if (monthlyIncome.compareTo(new BigDecimal("50000")) > 0) {
            return 15;
        }
        return 10;
    }

    private int calculateInvestmentRisk(BigDecimal totalInvested) {
        if (totalInvested != null && totalInvested.compareTo(new BigDecimal("500000")) > 0) {
            return 20;
        }
        if (totalInvested != null && totalInvested.compareTo(new BigDecimal("100000")) > 0) {
            return 15;
        }
        return 10;
    }

    private int calculateHorizonRisk(int investmentHorizon) {
        if (investmentHorizon > 10) {
            return 20;
        }
        if (investmentHorizon > 5) {
            return 10;
        }
        return 5;
    }

    private String determineRiskCategory(int riskScore) {
        if (riskScore >= 70) {
            return AGGRESSIVE;
        }
        if (riskScore >= 50) {
            return MODERATE;
        }
        return CONSERVATIVE;
    }
    
    // Inner classes for structured responses
    
    public static class RiskProfile {
        private final int riskScore;
        private final String riskCategory;
        
        public RiskProfile(int riskScore, String riskCategory) {
            this.riskScore = riskScore;
            this.riskCategory = riskCategory;
        }
        
        public int getRiskScore() { return riskScore; }
        public String getRiskCategory() { return riskCategory; }
    }
    
    public static class PortfolioRecommendation {
        private final String riskCategory;
        private final Map<String, BigDecimal> allocation;
        private final List<String> recommendations;
        private final BigDecimal expectedReturn;
        private final BigDecimal investmentAmount;
        
        public PortfolioRecommendation(String riskCategory, Map<String, BigDecimal> allocation,
                                      List<String> recommendations, BigDecimal expectedReturn,
                                      BigDecimal investmentAmount) {
            this.riskCategory = riskCategory;
            this.allocation = allocation;
            this.recommendations = recommendations;
            this.expectedReturn = expectedReturn;
            this.investmentAmount = investmentAmount;
        }
        
        public String getRiskCategory() { return riskCategory; }
        public Map<String, BigDecimal> getAllocation() { return allocation; }
        public List<String> getRecommendations() { return recommendations; }
        public BigDecimal getExpectedReturn() { return expectedReturn; }
        public BigDecimal getInvestmentAmount() { return investmentAmount; }
    }
    
    public static class DiversificationAnalysis {
        private final BigDecimal diversificationScore;
        private final Map<String, BigDecimal> currentAllocation;
        private final BigDecimal maxConcentration;
        private final String mostConcentratedAsset;
        private final List<String> recommendations;
        
        public DiversificationAnalysis(BigDecimal diversificationScore, Map<String, BigDecimal> currentAllocation,
                                      BigDecimal maxConcentration, String mostConcentratedAsset,
                                      List<String> recommendations) {
            this.diversificationScore = diversificationScore;
            this.currentAllocation = currentAllocation;
            this.maxConcentration = maxConcentration;
            this.mostConcentratedAsset = mostConcentratedAsset;
            this.recommendations = recommendations;
        }
        
        public BigDecimal getDiversificationScore() { return diversificationScore; }
        public Map<String, BigDecimal> getCurrentAllocation() { return currentAllocation; }
        public BigDecimal getMaxConcentration() { return maxConcentration; }
        public String getMostConcentratedAsset() { return mostConcentratedAsset; }
        public List<String> getRecommendations() { return recommendations; }
    }
    
    public static class TradingSignal {
        private final String assetName;
        private final String assetType;
        private final String signal;
        private final String reason;
        private final BigDecimal confidenceScore;
        
        public TradingSignal(String assetName, String assetType, String signal,
                           String reason, BigDecimal confidenceScore) {
            this.assetName = assetName;
            this.assetType = assetType;
            this.signal = signal;
            this.reason = reason;
            this.confidenceScore = confidenceScore;
        }
        
        public String getAssetName() { return assetName; }
        public String getAssetType() { return assetType; }
        public String getSignal() { return signal; }
        public String getReason() { return reason; }
        public BigDecimal getConfidenceScore() { return confidenceScore; }
    }
    
    public static class UserProfile {
        private final int age;
        private final BigDecimal monthlyIncome;
        private final int investmentHorizon; // years
        private final String investmentGoal;
        
        public UserProfile(int age, BigDecimal monthlyIncome, int investmentHorizon, String investmentGoal) {
            this.age = age;
            this.monthlyIncome = monthlyIncome;
            this.investmentHorizon = investmentHorizon;
            this.investmentGoal = investmentGoal;
        }
        
        public int getAge() { return age; }
        public BigDecimal getMonthlyIncome() { return monthlyIncome; }
        public int getInvestmentHorizon() { return investmentHorizon; }
        public String getInvestmentGoal() { return investmentGoal; }
    }
}
