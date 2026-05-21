package com.finance.repository;

import com.finance.model.entity.Investment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;

@Repository
public interface InvestmentRepository extends JpaRepository<Investment, Long> {
    
    List<Investment> findByUser_UserIdAndIsActive(Long userId, Boolean isActive);
    
    List<Investment> findByUser_UserIdOrderByCreatedAtDesc(Long userId);
    
    List<Investment> findByPortfolio_PortfolioIdAndIsActive(Long portfolioId, Boolean isActive);
    
    List<Investment> findByUser_UserIdAndInvestmentType(Long userId, String investmentType);
    
    @Query("SELECT SUM(i.currentValue) FROM Investment i WHERE i.user.userId = :userId " +
           "AND i.isActive = true")
    BigDecimal getTotalInvestmentValue(@Param("userId") Long userId);
    
    @Query("SELECT SUM(i.totalInvested) FROM Investment i WHERE i.user.userId = :userId " +
           "AND i.isActive = true")
    BigDecimal getTotalInvestedAmount(@Param("userId") Long userId);
    
    @Query("SELECT SUM(i.profitLoss) FROM Investment i WHERE i.user.userId = :userId " +
           "AND i.isActive = true")
    BigDecimal getTotalProfitLoss(@Param("userId") Long userId);
    
    @Query("SELECT i.investmentType, SUM(i.currentValue), COUNT(i) " +
           "FROM Investment i WHERE i.user.userId = :userId " +
           "AND i.isActive = true " +
           "GROUP BY i.investmentType")
    List<Object[]> getInvestmentTypeDistribution(@Param("userId") Long userId);
    
    @Query("SELECT i FROM Investment i WHERE i.user.userId = :userId " +
           "AND i.isActive = true " +
           "ORDER BY i.profitLossPercentage DESC")
    List<Investment> findTopPerformingInvestments(@Param("userId") Long userId);
    
    @Query("SELECT i FROM Investment i WHERE i.user.userId = :userId " +
           "AND i.isActive = true " +
           "ORDER BY i.profitLossPercentage ASC")
    List<Investment> findLowestPerformingInvestments(@Param("userId") Long userId);
    
    @Query("SELECT AVG(i.riskScore) FROM Investment i WHERE i.user.userId = :userId " +
           "AND i.isActive = true " +
           "AND i.riskScore IS NOT NULL")
    BigDecimal getAveragePortfolioRisk(@Param("userId") Long userId);
    
    @Query("SELECT COUNT(i) FROM Investment i WHERE i.user.userId = :userId " +
           "AND i.isActive = true")
    Long countActiveInvestmentsByUser(@Param("userId") Long userId);
}
