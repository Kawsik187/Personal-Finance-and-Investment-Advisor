package com.finance.repository;

import com.finance.model.entity.Budget;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface BudgetRepository extends JpaRepository<Budget, Long> {
    
    List<Budget> findByUser_IdAndIsActive(Long userId, Boolean isActive);
    
    List<Budget> findByUser_IdOrderByCreatedAtDesc(Long userId);
    
    Optional<Budget> findByUser_IdAndCategoryAndIsActive(
            Long userId, 
            String category, 
            Boolean isActive
    );
    
    @Query("SELECT b FROM Budget b WHERE b.user.id = :userId " +
           "AND b.isActive = true " +
           "AND b.startDate <= :currentDate " +
           "AND b.endDate >= :currentDate")
    List<Budget> findActiveBudgetsForCurrentPeriod(
            @Param("userId") Long userId,
            @Param("currentDate") LocalDate currentDate
    );
    
    @Query("SELECT b FROM Budget b WHERE b.user.id = :userId " +
           "AND b.isActive = true " +
           "AND (b.spentAmount / b.amount * 100) >= b.alertThresholdPercentage " +
           "AND b.alertEnabled = true")
    List<Budget> findBudgetsExceedingThreshold(@Param("userId") Long userId);
    
    @Query("SELECT b FROM Budget b WHERE b.user.id = :userId " +
           "AND b.isActive = true " +
           "AND b.spentAmount > b.amount")
    List<Budget> findOverBudgets(@Param("userId") Long userId);
    
    List<Budget> findByUser_IdAndBudgetPeriod(Long userId, String budgetPeriod);
    
    @Query("SELECT b FROM Budget b WHERE b.user.id = :userId " +
           "AND b.aiSuggested = true " +
           "AND b.isActive = true")
    List<Budget> findAISuggestedBudgets(@Param("userId") Long userId);
    
    @Query("SELECT COUNT(b) FROM Budget b WHERE b.user.id = :userId " +
           "AND b.isActive = true")
    Long countActiveBudgetsByUser(@Param("userId") Long userId);
}
