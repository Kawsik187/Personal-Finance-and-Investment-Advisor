package com.finance.repository;

import com.finance.model.entity.BankAccount;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

@Repository
public interface BankAccountRepository extends JpaRepository<BankAccount, Long> {
    
    List<BankAccount> findByUser_IdAndIsActive(Long userId, Boolean isActive);
    
    List<BankAccount> findByUser_IdOrderByCreatedAtDesc(Long userId);
    
    Optional<BankAccount> findByUser_IdAndIsPrimary(Long userId, Boolean isPrimary);
    
    List<BankAccount> findByUser_IdAndAccountType(Long userId, String accountType);
    
    @Query("SELECT SUM(ba.currentBalance) FROM BankAccount ba " +
           "WHERE ba.user.id = :userId " +
           "AND ba.isActive = true " +
           "AND ba.accountType IN ('SAVINGS', 'CURRENT')")
    BigDecimal getTotalBankBalance(@Param("userId") Long userId);
    
    @Query("SELECT ba FROM BankAccount ba WHERE ba.user.id = :userId " +
           "AND ba.autoSyncEnabled = true " +
           "AND ba.isActive = true")
    List<BankAccount> findAutoSyncEnabledAccounts(@Param("userId") Long userId);
    
    Optional<BankAccount> findByApiConnectionId(String apiConnectionId);
    
    @Query("SELECT COUNT(ba) FROM BankAccount ba WHERE ba.user.id = :userId " +
           "AND ba.isActive = true")
    Long countActiveAccountsByUser(@Param("userId") Long userId);
    
    List<BankAccount> findByUser_IdAndBankName(Long userId, String bankName);
}
