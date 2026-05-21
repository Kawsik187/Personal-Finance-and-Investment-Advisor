package com.finance.service;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * AI-powered transaction categorization service
 * Uses rule-based NLP and keyword matching
 * Can be extended with ML models
 */
@Service
public class AICategorizationService {
    
    private static final Map<String, List<String>> CATEGORY_KEYWORDS = new HashMap<>();
    
    static {
        // Food & Dining
        CATEGORY_KEYWORDS.put("FOOD_DINING", Arrays.asList(
                "restaurant", "cafe", "starbucks", "mcdonald", "pizza", "food",
                "swiggy", "zomato", "uber eats", "dining", "burger", "kitchen"
        ));
        
        // Groceries
        CATEGORY_KEYWORDS.put("GROCERIES", Arrays.asList(
                "grocery", "supermarket", "walmart", "target", "bigbasket",
                "grofers", "blinkit", "market", "fresh", "provisions"
        ));
        
        // Transportation
        CATEGORY_KEYWORDS.put("TRANSPORTATION", Arrays.asList(
                "uber", "lyft", "ola", "taxi", "metro", "bus", "fuel",
                "petrol", "gas station", "parking", "toll", "rapido"
        ));
        
        // Shopping
        CATEGORY_KEYWORDS.put("SHOPPING", Arrays.asList(
                "amazon", "flipkart", "myntra", "ajio", "mall", "shopping",
                "store", "retail", "fashion", "clothing", "shoes"
        ));
        
        // Entertainment
        CATEGORY_KEYWORDS.put("ENTERTAINMENT", Arrays.asList(
                "movie", "cinema", "netflix", "prime video", "spotify",
                "hotstar", "theater", "concert", "game", "entertainment"
        ));
        
        // Bills & Utilities
        CATEGORY_KEYWORDS.put("BILLS_UTILITIES", Arrays.asList(
                "electric", "electricity", "water", "gas", "internet",
                "broadband", "phone bill", "mobile", "airtel", "jio", "vi"
        ));
        
        // Healthcare
        CATEGORY_KEYWORDS.put("HEALTHCARE", Arrays.asList(
                "hospital", "clinic", "doctor", "pharmacy", "medical",
                "health", "medicine", "apollo", "medplus", "1mg"
        ));
        
        // Education
        CATEGORY_KEYWORDS.put("EDUCATION", Arrays.asList(
                "school", "college", "university", "course", "tuition",
                "udemy", "coursera", "books", "education", "training"
        ));
        
        // Investment
        CATEGORY_KEYWORDS.put("INVESTMENT", Arrays.asList(
                "investment", "mutual fund", "stock", "sip", "zerodha",
                "groww", "upstox", "trading", "demat", "portfolio"
        ));
        
        // Insurance
        CATEGORY_KEYWORDS.put("INSURANCE", Arrays.asList(
                "insurance", "premium", "policy", "lic", "hdfc life",
                "icici prudential", "health insurance", "term insurance"
        ));
        
        // Subscriptions
        CATEGORY_KEYWORDS.put("SUBSCRIPTIONS", Arrays.asList(
                "subscription", "membership", "recurring", "monthly fee",
                "annual fee", "prime", "pro", "premium"
        ));
        
        // Travel
        CATEGORY_KEYWORDS.put("TRAVEL", Arrays.asList(
                "flight", "hotel", "airbnb", "booking", "makemytrip",
                "goibibo", "travel", "airline", "airport", "vacation"
        ));
        
        // Personal Care
        CATEGORY_KEYWORDS.put("PERSONAL_CARE", Arrays.asList(
                "salon", "spa", "gym", "fitness", "beauty", "parlor",
                "haircut", "massage", "wellness"
        ));
    }
    
    /**
     * Categorize transaction using AI/ML techniques
     */
    public String categorizeTransaction(String description, String merchant, BigDecimal amount) {
        // Convert to lowercase for matching
        String searchText = (description + " " + merchant).toLowerCase();
        
        // Check category keywords
        for (Map.Entry<String, List<String>> entry : CATEGORY_KEYWORDS.entrySet()) {
            for (String keyword : entry.getValue()) {
                if (searchText.contains(keyword.toLowerCase())) {
                    return entry.getKey();
                }
            }
        }
        
        // Amount-based heuristics
        if (amount.compareTo(new BigDecimal("10000")) > 0) {
            return "LARGE_PURCHASE";
        }
        
        // Default category
        return "UNCATEGORIZED";
    }
    
    /**
     * Get confidence score for categorization (0-100)
     */
    public BigDecimal getCategorizationConfidence(String description, String merchant, String category) {
        String searchText = (description + " " + merchant).toLowerCase();
        List<String> keywords = CATEGORY_KEYWORDS.get(category);
        
        if (keywords == null) {
            return new BigDecimal("50");
        }
        
        int matchCount = 0;
        for (String keyword : keywords) {
            if (searchText.contains(keyword.toLowerCase())) {
                matchCount++;
            }
        }
        
        // Calculate confidence based on matches
        if (matchCount >= 2) {
            return new BigDecimal("95");
        } else if (matchCount == 1) {
            return new BigDecimal("75");
        } else {
            return new BigDecimal("30");
        }
    }
    
    /**
     * Extract merchant name from transaction description
     */
    public String extractMerchant(String description) {
        // Simple extraction - can be enhanced with ML models
        String[] words = description.split(" ");
        if (words.length > 0) {
            return words[0];
        }
        return "Unknown";
    }
    
    /**
     * Suggest category based on similar historical transactions
     */
    public String suggestCategory(List<String> historicalCategories) {
        if (historicalCategories.isEmpty()) {
            return "UNCATEGORIZED";
        }
        
        // Return most frequent category
        Map<String, Integer> frequency = new HashMap<>();
        for (String category : historicalCategories) {
            frequency.put(category, frequency.getOrDefault(category, 0) + 1);
        }
        
        return frequency.entrySet().stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse("UNCATEGORIZED");
    }
}
