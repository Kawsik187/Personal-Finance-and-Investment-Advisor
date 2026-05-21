package com.finance.service;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.finance.model.entity.AIInsight;
import com.finance.model.entity.Budget;
import com.finance.model.entity.UserEntity;
import com.finance.repository.AIInsightRepository;
import com.finance.repository.TransactionRepository;

@Service
@Transactional
public class AIInsightService {
    
    @Autowired
    private AIInsightRepository aiInsightRepository;
    
    @Autowired
    private TransactionRepository transactionRepository;
    
    /**
     * Get all active insights for a user
     */
    public List<AIInsight> getActiveInsights(Long userId) {
        return aiInsightRepository.findActiveInsightsByUser(userId, LocalDateTime.now());
    }
    
    /**
     * Get actionable insights
     */
    public List<AIInsight> getActionableInsights(Long userId) {
        return aiInsightRepository.findActionableInsights(userId);
    }
    
    /**
     * Create a new AI insight
     */
    public AIInsight createInsight(Long userId, String insightType, String title, 
                                   String description, String priority, BigDecimal impactAmount) {
        AIInsight insight = new AIInsight();
        
        // Set user reference (in real implementation, fetch from UserRepository)
        UserEntity user = new UserEntity();
        user.setId(userId);
        insight.setUser(user);
        
        insight.setInsightType(insightType);
        insight.setTitle(title);
        insight.setDescription(description);
        insight.setPriority(priority);
        insight.setImpactAmount(impactAmount);
        insight.setConfidenceScore(new BigDecimal("85.00")); // Default confidence
        
        // Set expiration (30 days from now)
        insight.setExpiresAt(LocalDateTime.now().plusDays(30));
        
        return aiInsightRepository.save(insight);
    }
    
    /**
     * Generate budget-related insights
     */
    public void generateBudgetInsights(Budget budget) {
        // Analyze if budget is realistic based on historical spending
        LocalDateTime threeMonthsAgo = LocalDateTime.now().minusMonths(3);
        BigDecimal historicalSpending = transactionRepository.getTotalExpensesByDateRange(
                budget.getUser().getId(),
                threeMonthsAgo,
                LocalDateTime.now()
        );
        
        if (historicalSpending != null) {
            BigDecimal avgMonthlySpending = historicalSpending.divide(
                    new BigDecimal("3"), 2, java.math.RoundingMode.HALF_UP
            );
            
            // Check if budget is significantly lower than average spending
            if (budget.getAmount().compareTo(avgMonthlySpending.multiply(new BigDecimal("0.7"))) < 0) {
                String title = "Budget may be too restrictive";
                String description = String.format(
                        "Your %s budget of ₹%.2f is 30%% lower than your average spending of ₹%.2f. " +
                        "Consider adjusting for more realistic goals.",
                        budget.getCategory(),
                        budget.getAmount(),
                        avgMonthlySpending
                );
                
                createInsight(
                        budget.getUser().getId(),
                        "BUDGET_INSIGHT",
                        title,
                        description,
                        "MEDIUM",
                        avgMonthlySpending.subtract(budget.getAmount())
                );
            }
        }
    }
    
    /**
     * Analyze spending patterns and generate insights
     */
    public void generateSpendingInsights(Long userId) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime currentMonthStart = now.withDayOfMonth(1).withHour(0).withMinute(0).withSecond(0);
        LocalDateTime lastMonthStart = currentMonthStart.minusMonths(1);
        LocalDateTime lastMonthEnd = currentMonthStart.minusSeconds(1);
        
        // Get current and last month spending
        BigDecimal currentMonthSpending = transactionRepository.getTotalExpensesByDateRange(
                userId, currentMonthStart, now
        );
        BigDecimal lastMonthSpending = transactionRepository.getTotalExpensesByDateRange(
                userId, lastMonthStart, lastMonthEnd
        );
        
        if (currentMonthSpending != null && lastMonthSpending != null && 
            lastMonthSpending.compareTo(BigDecimal.ZERO) > 0) {
            
            BigDecimal increase = currentMonthSpending.subtract(lastMonthSpending);
            BigDecimal percentageIncrease = increase.divide(lastMonthSpending, 4, java.math.RoundingMode.HALF_UP)
                    .multiply(new BigDecimal("100"));
            
            // Alert if spending increased by more than 20%
            if (percentageIncrease.compareTo(new BigDecimal("20")) > 0) {
                String title = "Unusual Spending Increase Detected";
                String description = String.format(
                        "Your spending has increased by %.2f%% compared to last month. " +
                        "Current: ₹%.2f, Previous: ₹%.2f",
                        percentageIncrease,
                        currentMonthSpending,
                        lastMonthSpending
                );
                
                createInsight(userId, "SPENDING_PATTERN", title, description, "HIGH", increase);
            }
        }
    }
    
    /**
     * Detect savings opportunities
     */
    public void generateSavingsOpportunities(Long userId) {
        LocalDateTime thirtyDaysAgo = LocalDateTime.now().minusDays(30);
        
        // Analyze category-wise spending
        List<Object[]> categorySpending = transactionRepository.getCategoryWiseExpenses(
                userId, thirtyDaysAgo, LocalDateTime.now()
        );
        
        for (Object[] spending : categorySpending) {
            String category = (String) spending[0];
            BigDecimal amount = (BigDecimal) spending[1];
            
            // Suggest savings on high-spending categories
            if (amount.compareTo(new BigDecimal("10000")) > 0) {
                String title = "Savings Opportunity in " + category;
                String description = String.format(
                        "You spent ₹%.2f on %s last month. " +
                        "Reducing by just 10%% could save ₹%.2f monthly.",
                        amount,
                        category,
                        amount.multiply(new BigDecimal("0.10"))
                );
                
                createInsight(
                        userId,
                        "SAVINGS_OPPORTUNITY",
                        title,
                        description,
                        "MEDIUM",
                        amount.multiply(new BigDecimal("0.10"))
                );
            }
        }
    }
    
    /**
     * Dismiss an insight
     */
    public void dismissInsight(Long insightId) {
        AIInsight insight = aiInsightRepository.findById(insightId)
                .orElseThrow(() -> new RuntimeException("Insight not found"));
        
        insight.setIsDismissed(true);
        insight.setDismissedAt(LocalDateTime.now());
        aiInsightRepository.save(insight);
    }
    
    /**
     * Mark insight action as taken
     */
    public void markActionTaken(Long insightId) {
        AIInsight insight = aiInsightRepository.findById(insightId)
                .orElseThrow(() -> new RuntimeException("Insight not found"));
        
        insight.setActionTaken(true);
        insight.setActionTakenAt(LocalDateTime.now());
        aiInsightRepository.save(insight);
    }
    
    /**
     * Get pending insights count
     */
    public Long getPendingInsightsCount(Long userId) {
        return aiInsightRepository.countPendingInsightsByUser(userId);
    }
}
