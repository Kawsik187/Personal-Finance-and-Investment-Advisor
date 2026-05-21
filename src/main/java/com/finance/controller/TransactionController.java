package com.finance.controller;

import com.finance.model.entity.TransactionEntity;
import com.finance.service.TransactionService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/transactions")
@CrossOrigin(origins = "*")
public class TransactionController {
    
    @Autowired
    private TransactionService transactionService;
    
    /**
     * Create a new transaction
     * POST /api/transactions
     */
    @PostMapping
    public ResponseEntity<TransactionEntity> createTransaction(@RequestBody TransactionEntity transaction) {
        try {
            TransactionEntity created = transactionService.createTransaction(transaction);
            return new ResponseEntity<>(created, HttpStatus.CREATED);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * Get all transactions for a user
     * GET /api/transactions/user/{userId}
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<TransactionEntity>> getUserTransactions(@PathVariable Long userId) {
        try {
            List<TransactionEntity> transactions = transactionService.getUserTransactions(userId);
            return new ResponseEntity<>(transactions, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * Get current month transactions
     * GET /api/transactions/user/{userId}/current-month
     */
    @GetMapping("/user/{userId}/current-month")
    public ResponseEntity<List<TransactionEntity>> getCurrentMonthTransactions(@PathVariable Long userId) {
        try {
            List<TransactionEntity> transactions = transactionService.getCurrentMonthTransactions(userId);
            return new ResponseEntity<>(transactions, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * Get transactions by date range
     * GET /api/transactions/user/{userId}/range?start=2024-01-01T00:00:00&end=2024-12-31T23:59:59
     */
    @GetMapping("/user/{userId}/range")
    public ResponseEntity<List<TransactionEntity>> getTransactionsByDateRange(
            @PathVariable Long userId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime end) {
        try {
            List<TransactionEntity> transactions = transactionService.getTransactionsByDateRange(userId, start, end);
            return new ResponseEntity<>(transactions, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * Get category-wise spending
     * GET /api/transactions/user/{userId}/category-spending?start=2024-01-01T00:00:00&end=2024-12-31T23:59:59
     */
    @GetMapping("/user/{userId}/category-spending")
    public ResponseEntity<Map<String, BigDecimal>> getCategoryWiseSpending(
            @PathVariable Long userId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime end) {
        try {
            Map<String, BigDecimal> spending = transactionService.getCategoryWiseSpending(userId, start, end);
            return new ResponseEntity<>(spending, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * Get total expenses for a period
     * GET /api/transactions/user/{userId}/total-expenses?start=2024-01-01T00:00:00&end=2024-12-31T23:59:59
     */
    @GetMapping("/user/{userId}/total-expenses")
    public ResponseEntity<BigDecimal> getTotalExpenses(
            @PathVariable Long userId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime end) {
        try {
            BigDecimal total = transactionService.getTotalExpenses(userId, start, end);
            return new ResponseEntity<>(total, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * Get total income for a period
     * GET /api/transactions/user/{userId}/total-income?start=2024-01-01T00:00:00&end=2024-12-31T23:59:59
     */
    @GetMapping("/user/{userId}/total-income")
    public ResponseEntity<BigDecimal> getTotalIncome(
            @PathVariable Long userId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime end) {
        try {
            BigDecimal total = transactionService.getTotalIncome(userId, start, end);
            return new ResponseEntity<>(total, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * Get cash flow (income - expenses)
     * GET /api/transactions/user/{userId}/cash-flow?start=2024-01-01T00:00:00&end=2024-12-31T23:59:59
     */
    @GetMapping("/user/{userId}/cash-flow")
    public ResponseEntity<BigDecimal> getCashFlow(
            @PathVariable Long userId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime start,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime end) {
        try {
            BigDecimal cashFlow = transactionService.calculateCashFlow(userId, start, end);
            return new ResponseEntity<>(cashFlow, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * Get recurring transactions
     * GET /api/transactions/user/{userId}/recurring
     */
    @GetMapping("/user/{userId}/recurring")
    public ResponseEntity<List<TransactionEntity>> getRecurringTransactions(@PathVariable Long userId) {
        try {
            List<TransactionEntity> transactions = transactionService.getRecurringTransactions(userId);
            return new ResponseEntity<>(transactions, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * Get spending analytics
     * GET /api/transactions/user/{userId}/analytics
     */
    @GetMapping("/user/{userId}/analytics")
    public ResponseEntity<Map<String, Object>> getSpendingAnalytics(@PathVariable Long userId) {
        try {
            Map<String, Object> analytics = transactionService.getSpendingAnalytics(userId);
            return new ResponseEntity<>(analytics, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * Update transaction
     * PUT /api/transactions/{id}
     */
    @PutMapping("/{id}")
    public ResponseEntity<TransactionEntity> updateTransaction(
            @PathVariable Long id,
            @RequestBody TransactionEntity transaction) {
        try {
            TransactionEntity updated = transactionService.updateTransaction(id, transaction);
            return new ResponseEntity<>(updated, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.NOT_FOUND);
        }
    }
    
    /**
     * Delete transaction
     * DELETE /api/transactions/{id}
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<HttpStatus> deleteTransaction(@PathVariable Long id) {
        try {
            transactionService.deleteTransaction(id);
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}
