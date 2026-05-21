package com.finance.repository;

import com.finance.model.entity.Subscription;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

@Repository
public interface SubscriptionRepository extends JpaRepository<Subscription, Long> {
    
    List<Subscription> findByUser_IdAndIsActive(Long userId, Boolean isActive);
    
    List<Subscription> findByUser_IdOrderByNextBillingDateAsc(Long userId);
    
    List<Subscription> findByUser_IdAndCategory(Long userId, String category);
    
    @Query("SELECT s FROM Subscription s WHERE s.user.id = :userId " +
           "AND s.isActive = true " +
           "AND s.autoRenewalEnabled = true " +
           "AND s.nextBillingDate <= :upcomingDate " +
           "ORDER BY s.nextBillingDate ASC")
    List<Subscription> findUpcomingRenewals(
            @Param("userId") Long userId,
            @Param("upcomingDate") LocalDateTime upcomingDate
    );
    
    @Query("SELECT SUM(s.amount) FROM Subscription s WHERE s.user.id = :userId " +
           "AND s.isActive = true " +
           "AND s.billingCycle = 'MONTHLY'")
    BigDecimal getTotalMonthlySubscriptionCost(@Param("userId") Long userId);
    
    @Query("SELECT SUM(s.amount) FROM Subscription s WHERE s.user.id = :userId " +
           "AND s.isActive = true " +
           "AND s.billingCycle = 'YEARLY'")
    BigDecimal getTotalYearlySubscriptionCost(@Param("userId") Long userId);
    
    @Query("SELECT SUM(s.totalSpent) FROM Subscription s WHERE s.user.id = :userId")
    BigDecimal getTotalSpentOnSubscriptions(@Param("userId") Long userId);
    
    @Query("SELECT s FROM Subscription s WHERE s.user.id = :userId " +
           "AND s.isActive = true " +
           "AND s.usageFrequency = 'LOW'")
    List<Subscription> findLowUsageSubscriptions(@Param("userId") Long userId);
    
    @Query("SELECT COUNT(s) FROM Subscription s WHERE s.user.id = :userId " +
           "AND s.isActive = true")
    Long countActiveSubscriptionsByUser(@Param("userId") Long userId);
    
    List<Subscription> findByUser_IdAndServiceNameContainingIgnoreCase(
            Long userId, 
            String serviceName
    );
}
