package com.finance.service;

import com.finance.dao.ExpenseDAO;
import com.finance.dao.IncomeDAO;
import com.finance.model.Expense;
import com.finance.model.Income;
import org.jfree.chart.ChartFactory;
import org.jfree.chart.JFreeChart;
import org.jfree.data.general.DefaultPieDataset;
import org.jfree.data.category.DefaultCategoryDataset;

import java.sql.SQLException;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@org.springframework.stereotype.Service
public class ReportService {
    private final ExpenseDAO expenseDAO;
    private final IncomeDAO incomeDAO;

    @org.springframework.beans.factory.annotation.Autowired
    public ReportService(ExpenseDAO expenseDAO, IncomeDAO incomeDAO) {
        this.expenseDAO = expenseDAO;
        this.incomeDAO = incomeDAO;
    }

    public JFreeChart generateExpensePieChart(int userId) {
        DefaultPieDataset dataset = new DefaultPieDataset();
        try {
            List<Expense> expenses = expenseDAO.getAllExpenses(userId);
            Map<String, Double> expensesByCategory = expenses.stream()
                    .collect(Collectors.groupingBy(Expense::getCategory, Collectors.summingDouble(Expense::getAmount)));

            expensesByCategory.forEach(dataset::setValue);

            JFreeChart chart = ChartFactory.createPieChart(
                    "Expenses by Category",
                    dataset,
                    true,
                    true,
                    false);

            ChartTheme.applyTheme(chart);
            return chart;
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    public JFreeChart generateIncomeVsExpenseBarChart(int userId) {
        DefaultCategoryDataset dataset = new DefaultCategoryDataset();
        try {
            double totalIncome = incomeDAO.getAllIncome(userId).stream().mapToDouble(Income::getAmount).sum();
            double totalExpense = expenseDAO.getAllExpenses(userId).stream().mapToDouble(Expense::getAmount).sum();

            dataset.addValue(totalIncome, "Amount", "Income");
            dataset.addValue(totalExpense, "Amount", "Expenses");

            JFreeChart chart = ChartFactory.createBarChart(
                    "Income vs Expenses",
                    "Type",
                    "Amount",
                    dataset);

            ChartTheme.applyTheme(chart);
            return chart;
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }
}
