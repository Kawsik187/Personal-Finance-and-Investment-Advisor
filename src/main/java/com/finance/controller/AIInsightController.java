package com.finance.controller;

import com.finance.model.entity.AIInsight;
import com.finance.service.AIInsightService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/insights")
@CrossOrigin(origins = "*")
public class AIInsightController {
    
    @Autowired
    private AIInsightService aiInsightService;
    
    /**
     * Get all active insights for a user
     * GET /api/insights/user/{userId}/active
     */
    @GetMapping("/user/{userId}/active")
    public ResponseEntity<List<AIInsight>> getActiveInsights(@PathVariable Long userId) {
        try {
            List<AIInsight> insights = aiInsightService.getActiveInsights(userId);
            return new ResponseEntity<>(insights, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * Get actionable insights
     * GET /api/insights/user/{userId}/actionable
     */
    @GetMapping("/user/{userId}/actionable")
    public ResponseEntity<List<AIInsight>> getActionableInsights(@PathVariable Long userId) {
        try {
            List<AIInsight> insights = aiInsightService.getActionableInsights(userId);
            return new ResponseEntity<>(insights, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * Generate spending insights for a user
     * POST /api/insights/user/{userId}/generate-spending
     */
    @PostMapping("/user/{userId}/generate-spending")
    public ResponseEntity<String> generateSpendingInsights(@PathVariable Long userId) {
        try {
            aiInsightService.generateSpendingInsights(userId);
            return new ResponseEntity<>("Spending insights generated successfully", HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>("Failed to generate insights", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * Generate savings opportunities
     * POST /api/insights/user/{userId}/generate-savings
     */
    @PostMapping("/user/{userId}/generate-savings")
    public ResponseEntity<String> generateSavingsOpportunities(@PathVariable Long userId) {
        try {
            aiInsightService.generateSavingsOpportunities(userId);
            return new ResponseEntity<>("Savings opportunities generated successfully", HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>("Failed to generate savings opportunities", HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
    
    /**
     * Dismiss an insight
     * PUT /api/insights/{id}/dismiss
     */
    @PutMapping("/{id}/dismiss")
    public ResponseEntity<String> dismissInsight(@PathVariable Long id) {
        try {
            aiInsightService.dismissInsight(id);
            return new ResponseEntity<>("Insight dismissed successfully", HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>("Failed to dismiss insight", HttpStatus.NOT_FOUND);
        }
    }
    
    /**
     * Mark insight action as taken
     * PUT /api/insights/{id}/action-taken
     */
    @PutMapping("/{id}/action-taken")
    public ResponseEntity<String> markActionTaken(@PathVariable Long id) {
        try {
            aiInsightService.markActionTaken(id);
            return new ResponseEntity<>("Action marked as taken", HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>("Failed to mark action", HttpStatus.NOT_FOUND);
        }
    }
    
    /**
     * Get pending insights count
     * GET /api/insights/user/{userId}/pending-count
     */
    @GetMapping("/user/{userId}/pending-count")
    public ResponseEntity<Long> getPendingInsightsCount(@PathVariable Long userId) {
        try {
            Long count = aiInsightService.getPendingInsightsCount(userId);
            return new ResponseEntity<>(count, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(0L, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}
