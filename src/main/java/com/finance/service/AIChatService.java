package com.finance.service;

import com.finance.dao.IncomeDAO;
import com.finance.dao.ExpenseDAO;
import java.sql.SQLException;

@org.springframework.stereotype.Service
public class AIChatService {

    private final IncomeDAO incomeDAO;
    private final ExpenseDAO expenseDAO;

    @org.springframework.beans.factory.annotation.Autowired
    public AIChatService(IncomeDAO incomeDAO, ExpenseDAO expenseDAO) {
        this.incomeDAO = incomeDAO;
        this.expenseDAO = expenseDAO;
    }

    public String generateResponse(int userId, String query) {
        String lowerQuery = query.toLowerCase();

        // Greeting
        if (lowerQuery.contains("hello") || lowerQuery.contains("hi") || lowerQuery.contains("hey")) {
            return "How can I help with your finances today? I can help you with investment advice, savings, and expense tracking.";
        }

        // About the AI
        if (lowerQuery.contains("who are you") || lowerQuery.contains("what can you do")) {
            return "I am your personal AI Financial Advisor. I can analyze your income, expenses, and investments to provide personalized recommendations.";
        }

        // Financial Data Requests
        if (lowerQuery.contains("income") && lowerQuery.contains("total")) {
            return "Your total income is " + getTotalIncome(userId);
        }
        if (lowerQuery.contains("expense") && lowerQuery.contains("total")) {
            return "Your total expenses are " + getTotalExpenses(userId);
        }
        if (lowerQuery.contains("savings") && lowerQuery.contains("rate")) {
            return "Your current savings rate is " + getSavingsRate(userId) + "%.";
        }

        // Investment Recommendations
        if (lowerQuery.contains("invest") || lowerQuery.contains("stock") || lowerQuery.contains("recommendation")) {
            return getInvestmentAdvice(userId);
        }

        // Budgeting
        if (lowerQuery.contains("budget") || lowerQuery.contains("limit")) {
            return "You should set budget limits for your major expense categories. Check the 'Budgets' tab to manage them.";
        }

        return "I'm sorry, I didn't quite catch that. Could you rephrase? You can ask about your 'savings', 'investments', or general 'financial advice'.";
    }

    private String getTotalIncome(int userId) {
        try {
            double total = incomeDAO.getAllIncome(userId).stream().mapToDouble(i -> i.getAmount()).sum();
            return String.format("$%.2f", total);
        } catch (SQLException e) {
            return "Unable to retrieve income data.";
        }
    }

    private String getTotalExpenses(int userId) {
        try {
            double total = expenseDAO.getAllExpenses(userId).stream().mapToDouble(e -> e.getAmount()).sum();
            return String.format("$%.2f", total);
        } catch (SQLException e) {
            return "Unable to retrieve expense data.";
        }
    }

    private String getSavingsRate(int userId) {
        try {
            double totalIncome = incomeDAO.getAllIncome(userId).stream().mapToDouble(i -> i.getAmount()).sum();
            double totalExpense = expenseDAO.getAllExpenses(userId).stream().mapToDouble(e -> e.getAmount()).sum();
            double savings = totalIncome - totalExpense;
            double rate = (totalIncome > 0) ? (savings / totalIncome) * 100 : 0;
            return String.format("%.2f", rate);
        } catch (SQLException e) {
            return "Unknown";
        }
    }

    private String getInvestmentAdvice(int userId) {
        try {
            double totalIncome = incomeDAO.getAllIncome(userId).stream().mapToDouble(i -> i.getAmount()).sum();
            double totalExpense = expenseDAO.getAllExpenses(userId).stream().mapToDouble(e -> e.getAmount()).sum();
            double savings = totalIncome - totalExpense;

            if (savings <= 0) {
                return "Since your savings are currently low, I recommend focusing on reducing discretionary expenses before investing.";
            } else if (savings < 5000) {
                return "With savings of " + String.format("$%.2f", savings)
                        + ", consider low-risk options like High-Yield Savings Accounts or Short-Term CDs.";
            } else {
                return "You have a healthy surplus of " + String.format("$%.2f", savings)
                        + "! Consider diversifying into Index Funds (S&P 500) or Blue-Chip Stocks like AAPL, MSFT, or GOOGL for long-term growth.";
            }
        } catch (SQLException e) {
            return "Unable to generate investment advice at this time.";
        }
    }
}
