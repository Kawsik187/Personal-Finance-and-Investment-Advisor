package com.finance.service;

import com.finance.model.entity.Budget;
import com.finance.repository.BudgetRepository;
import com.finance.repository.TransactionRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Service
@Transactional
public class BudgetService {
    
    @Autowired
    private BudgetRepository budgetRepository;
    
    @Autowired
    private TransactionRepository transactionRepository;
    
    @Autowired
    private AIInsightService aiInsightService;
    
    /**
     * Create a new budget
     */
    public Budget createBudget(Budget budget) {
        // Calculate initial remaining amount
        budget.setRemainingAmount(budget.getAmount());
        
        Budget saved = budgetRepository.save(budget);
        
        // Generate AI insights for the budget
        aiInsightService.generateBudgetInsights(saved);
        
        return saved;
    }
    
    /**
     * Get all budgets for a user
     */
    public List<Budget> getUserBudgets(Long userId) {
        return budgetRepository.findByUser_IdOrderByCreatedAtDesc(userId);
    }
    
    /**
     * Get active budgets for current period
     */
    public List<Budget> getActiveBudgets(Long userId) {
        return budgetRepository.findActiveBudgetsForCurrentPeriod(userId, LocalDate.now());
    }
    
    /**
     * Update budget spending when a new expense is recorded
     */
    public void updateBudgetSpending(Long userId, String category, BigDecimal amount) {
        Optional<Budget> budgetOpt = budgetRepository.findByUser_IdAndCategoryAndIsActive(
                userId, category, true
        );
        
        if (budgetOpt.isPresent()) {
            Budget budget = budgetOpt.get();
            BigDecimal currentSpent = budget.getSpentAmount();
            budget.setSpentAmount(currentSpent.add(amount));
            budget.setRemainingAmount(budget.getAmount().subtract(budget.getSpentAmount()));
            
            budgetRepository.save(budget);
            
            // Check if alert threshold is exceeded
            checkBudgetAlerts(budget);
        }
    }
    
    /**
     * Check budget alerts and generate notifications
     */
    private void checkBudgetAlerts(Budget budget) {
        if (!budget.getAlertEnabled()) {
            return;
        }
        
        BigDecimal usagePercentage = budget.getUsagePercentage();
        
        if (usagePercentage.compareTo(budget.getAlertThresholdPercentage()) >= 0) {
            // Generate alert insight
            String title = "Budget Alert: " + budget.getBudgetName();
            String description = String.format(
                    "You've used %.2f%% of your %s budget. Spent: ₹%.2f out of ₹%.2f",
                    usagePercentage,
                    budget.getCategory(),
                    budget.getSpentAmount(),
                    budget.getAmount()
            );
            
            aiInsightService.createInsight(
                    budget.getUser().getId(),
                    "BUDGET_ALERT",
                    title,
                    description,
                    "HIGH",
                    budget.getAmount().subtract(budget.getSpentAmount())
            );
        }
    }
    
    /**
     * Get budgets exceeding threshold
     */
    public List<Budget> getBudgetsExceedingThreshold(Long userId) {
        return budgetRepository.findBudgetsExceedingThreshold(userId);
    }
    
    /**
     * Get over-budget categories
     */
    public List<Budget> getOverBudgets(Long userId) {
        return budgetRepository.findOverBudgets(userId);
    }
    
    /**
     * AI-powered budget suggestions based on spending patterns
     */
    public List<Budget> generateAIBudgetSuggestions(Long userId) {
        LocalDateTime startDate = LocalDateTime.now().minusMonths(3).withDayOfMonth(1);
        LocalDateTime endDate = LocalDateTime.now();
        
        // Get spending by category for last 3 months
        List<Object[]> categorySpending = transactionRepository.getCategoryWiseExpenses(
                userId, startDate, endDate
        );
        
        // Create suggested budgets (simplified logic - can be enhanced with ML)
        // In real implementation, this would use historical patterns and ML models
        
        return budgetRepository.findAISuggestedBudgets(userId);
    }
    
    /**
     * Update budget
     */
    public Budget updateBudget(Long budgetId, Budget updatedBudget) {
        Optional<Budget> existingOpt = budgetRepository.findById(budgetId);
        if (existingOpt.isPresent()) {
            Budget existing = existingOpt.get();
            existing.setBudgetName(updatedBudget.getBudgetName());
            existing.setAmount(updatedBudget.getAmount());
            existing.setCategory(updatedBudget.getCategory());
            existing.setAlertThresholdPercentage(updatedBudget.getAlertThresholdPercentage());
            existing.setAlertEnabled(updatedBudget.getAlertEnabled());
            return budgetRepository.save(existing);
        }
        throw new RuntimeException("Budget not found");
    }
    
    /**
     * Delete budget
     */
    public void deleteBudget(Long budgetId) {
        budgetRepository.deleteById(budgetId);
    }
    
    /**
     * Get budget summary
     */
    public BudgetSummary getBudgetSummary(Long userId) {
        List<Budget> activeBudgets = getActiveBudgets(userId);
        
        BigDecimal totalBudgeted = BigDecimal.ZERO;
        BigDecimal totalSpent = BigDecimal.ZERO;
        int overBudgetCount = 0;
        
        for (Budget budget : activeBudgets) {
            totalBudgeted = totalBudgeted.add(budget.getAmount());
            totalSpent = totalSpent.add(budget.getSpentAmount());
            if (budget.isOverBudget()) {
                overBudgetCount++;
            }
        }
        
        return new BudgetSummary(
                activeBudgets.size(),
                totalBudgeted,
                totalSpent,
                totalBudgeted.subtract(totalSpent),
                overBudgetCount
        );
    }
    
    /**
     * Inner class for budget summary
     */
    public static class BudgetSummary {
        private int totalBudgets;
        private BigDecimal totalBudgeted;
        private BigDecimal totalSpent;
        private BigDecimal totalRemaining;
        private int overBudgetCount;
        
        public BudgetSummary(int totalBudgets, BigDecimal totalBudgeted, 
                           BigDecimal totalSpent, BigDecimal totalRemaining, 
                           int overBudgetCount) {
            this.totalBudgets = totalBudgets;
            this.totalBudgeted = totalBudgeted;
            this.totalSpent = totalSpent;
            this.totalRemaining = totalRemaining;
            this.overBudgetCount = overBudgetCount;
        }
        
        // Getters
        public int getTotalBudgets() { return totalBudgets; }
        public BigDecimal getTotalBudgeted() { return totalBudgeted; }
        public BigDecimal getTotalSpent() { return totalSpent; }
        public BigDecimal getTotalRemaining() { return totalRemaining; }
        public int getOverBudgetCount() { return overBudgetCount; }
    }
}
