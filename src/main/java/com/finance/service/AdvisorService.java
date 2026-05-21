package com.finance.service;

import com.finance.dao.ExpenseDAO;
import com.finance.dao.IncomeDAO;
import com.finance.model.Expense;
import com.finance.model.Income;
import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@org.springframework.stereotype.Service
public class AdvisorService {
    private final IncomeDAO incomeDAO;
    private final ExpenseDAO expenseDAO;

    @org.springframework.beans.factory.annotation.Autowired
    public AdvisorService(IncomeDAO incomeDAO, ExpenseDAO expenseDAO) {
        this.incomeDAO = incomeDAO;
        this.expenseDAO = expenseDAO;
    }

    public String generateFinancialAdvice(int userId) {
        StringBuilder advice = new StringBuilder();

        try {
            double totalIncome = incomeDAO.getAllIncome(userId).stream().mapToDouble(Income::getAmount).sum();
            List<Expense> expenses = expenseDAO.getAllExpenses(userId);
            double totalExpense = expenses.stream().mapToDouble(Expense::getAmount).sum();

            double savings = totalIncome - totalExpense;
            double savingsRate = (totalIncome > 0) ? (savings / totalIncome) * 100 : 0;

            advice.append("=== Financial Health Check ===\n");
            advice.append(String.format("Total Income: $%.2f\n", totalIncome));
            advice.append(String.format("Total Expenses: $%.2f\n", totalExpense));
            advice.append(String.format("Net Savings: $%.2f\n", savings));
            advice.append(String.format("Savings Rate: %.2f%%\n\n", savingsRate));

            if (savingsRate < 20) {
                advice.append("⚠️ WARNING: Your savings rate is below recommended 20%.\n");
                advice.append("   - Review your discretionary spending.\n");
            } else {
                advice.append("✅ Great job! You are saving a healthy portion of your income.\n");
            }

            // Simple Analysis by Category
            Map<String, Double> expensesByCategory = expenses.stream()
                    .collect(Collectors.groupingBy(Expense::getCategory, Collectors.summingDouble(Expense::getAmount)));

            advice.append("\n=== Spending Analysis ===\n");
            expensesByCategory.forEach((cat, amt) -> {
                if (amt > totalIncome * 0.3) {
                    advice.append("⚠️ High spending in " + cat + " (" + String.format("$%.2f", amt) + ")\n");
                }
            });

            // Investment Suggestion
            advice.append("\n=== Investment Suggestions ===\n");
            if (savings > 5000) {
                advice.append("💡 You have surplus savings! Consider:\n");
                advice.append("   1. Diversified Mutual Funds (Medium Risk)\n");
                advice.append("   2. Blue-chip Stocks (Medium-High Risk)\n");
            } else if (savings > 1000) {
                advice.append("💡 Consider starting a Recurring Deposit (RD) or SIP.\n");
            } else {
                advice.append("💡 Focus on building an Emergency Fund first.\n");
            }

        } catch (SQLException e) {
            return "Error generating advice: " + e.getMessage();
        }

        return advice.toString();
    }
}
