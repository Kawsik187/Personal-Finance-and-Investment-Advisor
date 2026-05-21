package com.finance.repository;

import com.finance.model.entity.Goal;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface GoalRepository extends JpaRepository<Goal, Long> {
    
    List<Goal> findByUser_IdAndIsActive(Long userId, Boolean isActive);
    
    List<Goal> findByUser_IdOrderByTargetDateAsc(Long userId);
    
    List<Goal> findByUser_IdAndIsAchieved(Long userId, Boolean isAchieved);
    
    List<Goal> findByUser_IdAndGoalType(Long userId, String goalType);
    
    @Query("SELECT g FROM Goal g WHERE g.user.id = :userId " +
           "AND g.isActive = true " +
           "AND g.isAchieved = false " +
           "ORDER BY g.priority DESC, g.targetDate ASC")
    List<Goal> findActiveGoalsByPriority(@Param("userId") Long userId);
    
    @Query("SELECT g FROM Goal g WHERE g.user.id = :userId " +
           "AND g.isActive = true " +
           "AND g.targetDate < :currentDate " +
           "AND g.isAchieved = false")
    List<Goal> findOverdueGoals(
            @Param("userId") Long userId,
            @Param("currentDate") LocalDate currentDate
    );
    
    @Query("SELECT SUM(g.targetAmount) FROM Goal g WHERE g.user.id = :userId " +
           "AND g.isActive = true " +
           "AND g.isAchieved = false")
    BigDecimal getTotalTargetAmount(@Param("userId") Long userId);
    
    @Query("SELECT SUM(g.currentAmount) FROM Goal g WHERE g.user.id = :userId " +
           "AND g.isActive = true")
    BigDecimal getTotalSavedAmount(@Param("userId") Long userId);
    
    @Query("SELECT COUNT(g) FROM Goal g WHERE g.user.id = :userId " +
           "AND g.isAchieved = true")
    Long countAchievedGoals(@Param("userId") Long userId);
    
    @Query("SELECT g FROM Goal g WHERE g.user.id = :userId " +
           "AND g.isActive = true " +
           "AND g.progressPercentage >= 90 " +
           "AND g.isAchieved = false")
    List<Goal> findNearCompletionGoals(@Param("userId") Long userId);
}
