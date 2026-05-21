package com.finance.controller;

import com.finance.model.entity.Budget;
import com.finance.service.BudgetService;
import com.finance.service.BudgetService.BudgetSummary;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/budgets")
@CrossOrigin(origins = "*")
public class BudgetController {
    
    @Autowired
    private BudgetService budgetService;
    
    /**
     * Create a new budget
     * POST /api/budgets
     */
    @PostMapping
    public ResponseEntity<Budget> createBudget(@RequestBody Budget budget) {
        try {
            Budget created = budgetService.createBudget(budget);
            return new ResponseEntity<>(created, HttpStatus.CREATED);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * Get all budgets for a user
     * GET /api/budgets/user/{userId}
     */
    @GetMapping("/user/{userId}")
    public ResponseEntity<List<Budget>> getUserBudgets(@PathVariable Long userId) {
        try {
            List<Budget> budgets = budgetService.getUserBudgets(userId);
            return new ResponseEntity<>(budgets, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * Get active budgets for current period
     * GET /api/budgets/user/{userId}/active
     */
    @GetMapping("/user/{userId}/active")
    public ResponseEntity<List<Budget>> getActiveBudgets(@PathVariable Long userId) {
        try {
            List<Budget> budgets = budgetService.getActiveBudgets(userId);
            return new ResponseEntity<>(budgets, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * Get budgets exceeding threshold
     * GET /api/budgets/user/{userId}/exceeding-threshold
     */
    @GetMapping("/user/{userId}/exceeding-threshold")
    public ResponseEntity<List<Budget>> getBudgetsExceedingThreshold(@PathVariable Long userId) {
        try {
            List<Budget> budgets = budgetService.getBudgetsExceedingThreshold(userId);
            return new ResponseEntity<>(budgets, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * Get over-budget categories
     * GET /api/budgets/user/{userId}/over-budget
     */
    @GetMapping("/user/{userId}/over-budget")
    public ResponseEntity<List<Budget>> getOverBudgets(@PathVariable Long userId) {
        try {
            List<Budget> budgets = budgetService.getOverBudgets(userId);
            return new ResponseEntity<>(budgets, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * Get AI budget suggestions
     * GET /api/budgets/user/{userId}/ai-suggestions
     */
    @GetMapping("/user/{userId}/ai-suggestions")
    public ResponseEntity<List<Budget>> getAIBudgetSuggestions(@PathVariable Long userId) {
        try {
            List<Budget> suggestions = budgetService.generateAIBudgetSuggestions(userId);
            return new ResponseEntity<>(suggestions, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * Get budget summary
     * GET /api/budgets/user/{userId}/summary
     */
    @GetMapping("/user/{userId}/summary")
    public ResponseEntity<BudgetSummary> getBudgetSummary(@PathVariable Long userId) {
        try {
            BudgetSummary summary = budgetService.getBudgetSummary(userId);
            return new ResponseEntity<>(summary, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * Update budget
     * PUT /api/budgets/{id}
     */
    @PutMapping("/{id}")
    public ResponseEntity<Budget> updateBudget(
            @PathVariable Long id,
            @RequestBody Budget budget) {
        try {
            Budget updated = budgetService.updateBudget(id, budget);
            return new ResponseEntity<>(updated, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.NOT_FOUND);
        }
    }
    
    /**
     * Delete budget
     * DELETE /api/budgets/{id}
     */
    @DeleteMapping("/{id}")
    public ResponseEntity<HttpStatus> deleteBudget(@PathVariable Long id) {
        try {
            budgetService.deleteBudget(id);
            return new ResponseEntity<>(HttpStatus.NO_CONTENT);
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}
