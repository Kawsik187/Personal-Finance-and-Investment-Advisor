package com.finance.service;

import com.finance.model.entity.TransactionEntity;
import com.finance.repository.TransactionRepository;
import jakarta.persistence.EntityNotFoundException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.time.temporal.TemporalAdjusters;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

@Service
@Transactional
public class TransactionService {

    private final TransactionRepository transactionRepository;

    private final AICategorizationService aiCategorizationService;

    private final BudgetService budgetService;

    public TransactionService(
            TransactionRepository transactionRepository,
            AICategorizationService aiCategorizationService,
            BudgetService budgetService) {
        this.transactionRepository = transactionRepository;
        this.aiCategorizationService = aiCategorizationService;
        this.budgetService = budgetService;
    }
    
    /**
     * Create a new transaction with AI categorization
     */
    public TransactionEntity createTransaction(TransactionEntity transaction) {
        // AI-powered categorization if category not provided
        if (transaction.getCategory() == null || transaction.getCategory().isEmpty()) {
            transaction.setCategory(aiCategorizationService.categorizeTransaction(
                    transaction.getDescription(),
                    transaction.getMerchant(),
                    transaction.getAmount()
            ));
            transaction.setAiCategorized(true);
        }
        
        // Detect recurring patterns
        transaction.setIsRecurring(detectRecurringPattern(transaction));
        
        TransactionEntity savedTransaction = transactionRepository.save(transaction);
        
        // Update budget if it's an expense
        if (TransactionEntity.TransactionType.EXPENSE.equals(transaction.getTransactionType())) {
            budgetService.updateBudgetSpending(
                    transaction.getUser().getId(),
                    transaction.getCategory(),
                    transaction.getAmount()
            );
        }
        
        return savedTransaction;
    }
    
    /**
     * Get all transactions for a user
     */
    public List<TransactionEntity> getUserTransactions(Long userId) {
        return transactionRepository.findByUser_UserIdOrderByTransactionDateDesc(userId);
    }
    
    /**
     * Get transactions by date range
     */
    public List<TransactionEntity> getTransactionsByDateRange(
            Long userId, 
            LocalDateTime startDate,
            LocalDateTime endDate) {
        return transactionRepository.findByUser_UserIdAndTransactionDateBetween(
                userId, startDate, endDate
        );
    }
    
    /**
     * Get current month transactions
     */
    public List<TransactionEntity> getCurrentMonthTransactions(Long userId) {
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime startOfMonth = now
                .withDayOfMonth(1)
                .withHour(0)
                .withMinute(0)
                .withSecond(0);
        LocalDateTime endOfMonth = now
                .with(TemporalAdjusters.lastDayOfMonth())
                .withHour(23)
                .withMinute(59)
                .withSecond(59);
        
        return getTransactionsByDateRange(userId, startOfMonth, endOfMonth);
    }
    
    /**
     * Get spending by category
     */
    public Map<String, BigDecimal> getCategoryWiseSpending(
            Long userId, 
            LocalDateTime startDate,
            LocalDateTime endDate) {
        List<Object[]> results = transactionRepository.getCategoryWiseExpenses(
                userId, startDate, endDate
        );
        
        Map<String, BigDecimal> categorySpending = new HashMap<>();
        for (Object[] result : results) {
            categorySpending.put((String) result[0], (BigDecimal) result[1]);
        }
        
        return categorySpending;
    }
    
    /**
     * Get total expenses for a period
     */
    public BigDecimal getTotalExpenses(
            Long userId, 
            LocalDateTime startDate,
            LocalDateTime endDate) {
        BigDecimal total = transactionRepository.getTotalExpensesByDateRange(
                userId, startDate, endDate
        );
        return total != null ? total : BigDecimal.ZERO;
    }
    
    /**
     * Get total income for a period
     */
    public BigDecimal getTotalIncome(
            Long userId, 
            LocalDateTime startDate,
            LocalDateTime endDate) {
        BigDecimal total = transactionRepository.getTotalIncomeByDateRange(
                userId, startDate, endDate
        );
        return total != null ? total : BigDecimal.ZERO;
    }
    
    /**
     * Calculate cash flow (income - expenses)
     */
    public BigDecimal calculateCashFlow(
            Long userId, 
            LocalDateTime startDate,
            LocalDateTime endDate) {
        BigDecimal income = getTotalIncome(userId, startDate, endDate);
        BigDecimal expenses = getTotalExpenses(userId, startDate, endDate);
        return income.subtract(expenses);
    }
    
    /**
     * Get recurring transactions
     */
    public List<TransactionEntity> getRecurringTransactions(Long userId) {
        return transactionRepository.findRecurringTransactions(userId);
    }
    
    /**
     * Detect if transaction is recurring
     */
        private boolean detectRecurringPattern(TransactionEntity transaction) {
        // Check for similar transactions in the past
        List<TransactionEntity> similarTransactions = transactionRepository
            .findByUser_UserIdAndMerchantNameContainingIgnoreCase(
                        transaction.getUser().getId(),
                        transaction.getMerchant()
                );
        
        // If 3+ similar transactions found, mark as recurring
        return similarTransactions.size() >= 3;
    }
    
    /**
     * Update transaction
     */
    public TransactionEntity updateTransaction(Long transactionId, TransactionEntity updatedTransaction) {
        Optional<TransactionEntity> existingOpt = transactionRepository.findById(transactionId);
        if (existingOpt.isPresent()) {
            TransactionEntity existing = existingOpt.get();
            existing.setDescription(updatedTransaction.getDescription());
            existing.setAmount(updatedTransaction.getAmount());
            existing.setCategory(updatedTransaction.getCategory());
            existing.setMerchant(updatedTransaction.getMerchant());
            existing.setNotes(updatedTransaction.getNotes());
            return transactionRepository.save(existing);
        }
        throw new EntityNotFoundException("Transaction not found");
    }
    
    /**
     * Delete transaction
     */
    public void deleteTransaction(Long transactionId) {
        transactionRepository.deleteById(transactionId);
    }
    
    /**
     * Get spending trends and analytics
     */
    public Map<String, Object> getSpendingAnalytics(Long userId) {
        Map<String, Object> analytics = new HashMap<>();
        
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime startOfMonth = now.withDayOfMonth(1).withHour(0).withMinute(0).withSecond(0);
        LocalDateTime startOfLastMonth = startOfMonth.minusMonths(1);
        LocalDateTime endOfLastMonth = startOfMonth.minusSeconds(1);
        
        // Current month spending
        BigDecimal currentMonthSpending = getTotalExpenses(userId, startOfMonth, now);
        
        // Last month spending
        BigDecimal lastMonthSpending = getTotalExpenses(userId, startOfLastMonth, endOfLastMonth);
        
        // Calculate trend
        BigDecimal spendingChange = currentMonthSpending.subtract(lastMonthSpending);
        BigDecimal percentageChange = BigDecimal.ZERO;
        if (lastMonthSpending.compareTo(BigDecimal.ZERO) > 0) {
            percentageChange = spendingChange.divide(lastMonthSpending, 4, RoundingMode.HALF_UP)
                    .multiply(new BigDecimal("100"));
        }
        
        analytics.put("currentMonthSpending", currentMonthSpending);
        analytics.put("lastMonthSpending", lastMonthSpending);
        analytics.put("spendingChange", spendingChange);
        analytics.put("percentageChange", percentageChange);
        analytics.put("categoryBreakdown", getCategoryWiseSpending(userId, startOfMonth, now));
        
        return analytics;
    }
}
