package com.finance.repository;

import com.finance.model.entity.AIInsight;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface AIInsightRepository extends JpaRepository<AIInsight, Long> {
    
    List<AIInsight> findByUser_IdOrderByCreatedAtDesc(Long userId);
    
    @Query("SELECT ai FROM AIInsight ai WHERE ai.user.id = :userId " +
           "AND ai.isDismissed = false " +
           "AND ai.actionTaken = false " +
           "AND (ai.expiresAt IS NULL OR ai.expiresAt > :currentTime) " +
           "ORDER BY ai.priority DESC, ai.createdAt DESC")
    List<AIInsight> findActiveInsightsByUser(
            @Param("userId") Long userId,
            @Param("currentTime") LocalDateTime currentTime
    );
    
    List<AIInsight> findByUser_IdAndInsightType(Long userId, String insightType);
    
    @Query("SELECT ai FROM AIInsight ai WHERE ai.user.id = :userId " +
           "AND ai.actionable = true " +
           "AND ai.actionTaken = false " +
           "AND ai.isDismissed = false " +
           "ORDER BY ai.priority DESC")
    List<AIInsight> findActionableInsights(@Param("userId") Long userId);
    
    @Query("SELECT ai FROM AIInsight ai WHERE ai.user.id = :userId " +
           "AND ai.priority = :priority " +
           "AND ai.isDismissed = false " +
           "ORDER BY ai.createdAt DESC")
    List<AIInsight> findByUserAndPriority(
            @Param("userId") Long userId,
            @Param("priority") String priority
    );
    
    @Query("SELECT COUNT(ai) FROM AIInsight ai WHERE ai.user.id = :userId " +
           "AND ai.isDismissed = false " +
           "AND ai.actionTaken = false")
    Long countPendingInsightsByUser(@Param("userId") Long userId);
    
    @Query("SELECT ai FROM AIInsight ai WHERE ai.expiresAt < :currentTime " +
           "AND ai.isDismissed = false")
    List<AIInsight> findExpiredInsights(@Param("currentTime") LocalDateTime currentTime);
}
