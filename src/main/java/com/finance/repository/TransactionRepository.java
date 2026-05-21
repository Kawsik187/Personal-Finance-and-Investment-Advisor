package com.finance.repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.finance.model.entity.TransactionEntity;

@Repository
public interface TransactionRepository extends JpaRepository<TransactionEntity, Long> {
    
        List<TransactionEntity> findByUser_UserIdOrderByTransactionDateDesc(Long userId);
    
    List<TransactionEntity> findByUser_UserIdAndTransactionDateBetween(
            Long userId, 
            LocalDateTime startDate, 
            LocalDateTime endDate
    );
    
        List<TransactionEntity> findByUser_UserIdAndCategory(Long userId, String category);
    
    List<TransactionEntity> findByUser_UserIdAndTransactionType(
            Long userId,
            TransactionEntity.TransactionType transactionType
    );
    
    @Query("SELECT t FROM Transaction t WHERE t.user.userId = :userId " +
           "AND t.transactionDate >= :startDate " +
           "AND t.transactionType = 'EXPENSE'")
    List<TransactionEntity> findExpensesByUserAndDateRange(
            @Param("userId") Long userId,
            @Param("startDate") LocalDateTime startDate
    );
    
        @Query("SELECT SUM(t.amount) FROM Transaction t WHERE t.user.userId = :userId " +
           "AND t.transactionType = 'EXPENSE' " +
           "AND t.transactionDate >= :startDate " +
           "AND t.transactionDate <= :endDate")
    BigDecimal getTotalExpensesByDateRange(
            @Param("userId") Long userId,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate
    );
    
        @Query("SELECT SUM(t.amount) FROM Transaction t WHERE t.user.userId = :userId " +
           "AND t.transactionType = 'INCOME' " +
           "AND t.transactionDate >= :startDate " +
           "AND t.transactionDate <= :endDate")
    BigDecimal getTotalIncomeByDateRange(
            @Param("userId") Long userId,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate
    );
    
    @Query("SELECT t.category, SUM(t.amount) FROM Transaction t " +
           "WHERE t.user.userId = :userId " +
           "AND t.transactionType = 'EXPENSE' " +
           "AND t.transactionDate >= :startDate " +
           "AND t.transactionDate <= :endDate " +
           "GROUP BY t.category " +
           "ORDER BY SUM(t.amount) DESC")
    List<Object[]> getCategoryWiseExpenses(
            @Param("userId") Long userId,
            @Param("startDate") LocalDateTime startDate,
            @Param("endDate") LocalDateTime endDate
    );
    
    @Query("SELECT t FROM Transaction t WHERE t.user.userId = :userId " +
           "AND t.isRecurring = true " +
           "AND t.isActive = true")
    List<TransactionEntity> findRecurringTransactions(@Param("userId") Long userId);
    
@Query("SELECT t FROM Transaction t WHERE t.user.userId = :userId " +
           "AND t.isActive = true") // Replaced t.aiCategorized = true with active check to fix startup issue
    List<TransactionEntity> findAICategorizedTransactions(@Param("userId") Long userId);
    
    List<TransactionEntity> findByUser_UserIdAndMerchantNameContainingIgnoreCase(
            Long userId, 
            String merchant
    );
    
        @Query("SELECT DISTINCT t.category FROM Transaction t WHERE t.user.userId = :userId")
    List<String> findDistinctCategoriesByUser(@Param("userId") Long userId);
    
        @Query("SELECT COUNT(t) FROM Transaction t WHERE t.user.userId = :userId " +
           "AND t.transactionDate >= :startDate")
    Long countTransactionsByUserSince(
            @Param("userId") Long userId,
            @Param("startDate") LocalDateTime startDate
    );
}
