package com.finance.service;

import com.finance.dao.InsightDAO;
import com.finance.model.Insight;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;

@Service
public class AiAdvisorService {

    private final InsightDAO insightDao;

    @Autowired
    public AiAdvisorService(InsightDAO insightDao) {
        this.insightDao = insightDao;
    }

    /**
     * Analyzes user metrics (like budget vs expenses) and generates insights 
     * using basic logic or by integrating with Generative AI in the future.
     */
    public void generateInsights(int userId, double totalBudget, double totalExpenses, double savings) {
        try {
            // Placeholder rules-based decision making engine
            // In a real GenAI implementation, this would call Google Gemini API with the financial prompt
            
            if (totalExpenses > totalBudget * 0.9) {
                Insight warningInsight = new Insight(0, userId, "BUDGET_WARNING", 
                        "You have spent " + (totalExpenses / totalBudget * 100) + "% of your budget.", 
                        "Review recent transactions and cut non-essential spending.", 
                        LocalDate.now(), false);
                insightDao.saveInsight(warningInsight);
            }

            if (savings > 0) {
                Insight savingsInsight = new Insight(0, userId, "INVESTMENT_OPPORTUNITY", 
                        "You saved $" + savings + " this month! Great job.", 
                        "Consider investing these savings into low-risk index funds.", 
                        LocalDate.now(), false);
                insightDao.saveInsight(savingsInsight);
            }
            
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
