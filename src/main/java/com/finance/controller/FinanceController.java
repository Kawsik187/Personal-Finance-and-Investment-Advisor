package com.finance.controller;

import com.finance.dao.BudgetDAO;
import com.finance.dao.ExpenseDAO;
import com.finance.dao.IncomeDAO;
import com.finance.dao.InvestmentDAO;
import com.finance.model.Budget;
import com.finance.model.Expense;
import com.finance.model.Income;
import com.finance.model.Investment;
import com.finance.service.AIChatService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.sql.SQLException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.stream.Collectors;

@RestController
@RequestMapping("/api/finance")
public class FinanceController {

    private final IncomeDAO incomeDAO;
    private final ExpenseDAO expenseDAO;
    private final BudgetDAO budgetDAO;
    private final InvestmentDAO investmentDAO;
    private final AIChatService aiChatService;

    @Autowired
    public FinanceController(IncomeDAO incomeDAO, ExpenseDAO expenseDAO, BudgetDAO budgetDAO, InvestmentDAO investmentDAO, AIChatService aiChatService) {
        this.incomeDAO = incomeDAO;
        this.expenseDAO = expenseDAO;
        this.budgetDAO = budgetDAO;
        this.investmentDAO = investmentDAO;
        this.aiChatService = aiChatService;
    }

    @GetMapping("/dashboard")
    public ResponseEntity<?> getDashboard(@RequestParam int userId) {
        try {
            List<Income> incomes = incomeDAO.getAllIncome(userId);
            List<Expense> expenses = expenseDAO.getAllExpenses(userId);

            double totalIncome = incomes.stream().mapToDouble(Income::getAmount).sum();
            double totalExpense = expenses.stream().mapToDouble(Expense::getAmount).sum();
            double netBalance = totalIncome - totalExpense;

            // Simple mock for chart data - in reality we would group by month
            List<Double> incomeHistory = Arrays.asList(0.0, 0.0, 0.0, 0.0, 0.0, totalIncome);
            List<Double> expenseHistory = Arrays.asList(0.0, 0.0, 0.0, 0.0, 0.0, totalExpense);
            List<String> months = Arrays.asList("Jan", "Feb", "Mar", "Apr", "May", "Jun");

            // Expense breakdown by category
            Map<String, Double> expenseBreakdown = expenses.stream()
                .collect(Collectors.groupingBy(
                    Expense::getCategory,
                    Collectors.summingDouble(Expense::getAmount)
                ));

            // Format response
            Map<String, Object> response = new HashMap<>();
            response.put("totalIncome", totalIncome);
            response.put("totalExpense", totalExpense);
            response.put("netBalance", netBalance);
            
            Map<String, Object> chartData = new HashMap<>();
            chartData.put("months", months);
            chartData.put("incomeHistory", incomeHistory);
            chartData.put("expenseHistory", expenseHistory);
            chartData.put("expenseCategories", new ArrayList<>(expenseBreakdown.keySet()));
            chartData.put("expenseValues", new ArrayList<>(expenseBreakdown.values()));
            response.put("chartData", chartData);

            return ResponseEntity.ok(response);
        } catch (SQLException e) {
            return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/transactions")
    public ResponseEntity<?> getTransactions(@RequestParam int userId) {
        try {
            List<Income> incomes = incomeDAO.getAllIncome(userId);
            List<Expense> expenses = expenseDAO.getAllExpenses(userId);

            List<Map<String, Object>> transactions = new ArrayList<>();
            DateTimeFormatter formatter = DateTimeFormatter.ofPattern("MMM dd, yyyy");

            for (Income inc : incomes) {
                Map<String, Object> tx = new HashMap<>();
                tx.put("title", inc.getSource());
                tx.put("date", inc.getDate().format(formatter));
                tx.put("amount", String.format("+$%.2f", inc.getAmount()));
                tx.put("type", "inc");
                tx.put("sortDate", inc.getDate());
                transactions.add(tx);
            }

            for (Expense exp : expenses) {
                Map<String, Object> tx = new HashMap<>();
                tx.put("title", exp.getDescription());
                tx.put("date", exp.getDate().format(formatter));
                tx.put("amount", String.format("-$%.2f", exp.getAmount()));
                tx.put("type", "exp");
                tx.put("sortDate", exp.getDate());
                transactions.add(tx);
            }

            transactions.sort((a, b) -> ((LocalDate)b.get("sortDate")).compareTo((LocalDate)a.get("sortDate")));

            return ResponseEntity.ok(transactions);
        } catch (SQLException e) {
            return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/budgets")
    public ResponseEntity<?> getBudgets(@RequestParam int userId) {
        try {
            List<Budget> budgets = budgetDAO.getAllBudgets(userId);
            List<Expense> expenses = expenseDAO.getAllExpenses(userId);
            
            LocalDate now = LocalDate.now();
            int currentMonth = now.getMonthValue();
            int currentYear = now.getYear();

            List<Map<String, Object>> result = new ArrayList<>();
            for (Budget b : budgets) {
                if (b.getMonth() == currentMonth && b.getYear() == currentYear) {
                    double spent = expenses.stream()
                        .filter(e -> e.getCategory().equalsIgnoreCase(b.getCategory()) && 
                                     e.getDate().getMonthValue() == currentMonth &&
                                     e.getDate().getYear() == currentYear)
                        .mapToDouble(Expense::getAmount)
                        .sum();
                        
                    Map<String, Object> bMap = new HashMap<>();
                    bMap.put("title", b.getCategory());
                    bMap.put("spent", spent);
                    bMap.put("total", b.getLimitAmount());
                    result.add(bMap);
                }
            }
            return ResponseEntity.ok(result);
        } catch (SQLException e) {
            return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/investments")
    public ResponseEntity<?> getInvestments(@RequestParam int userId) {
        try {
            List<Investment> investments = investmentDAO.getAllInvestments(userId);
            List<Map<String, Object>> result = new ArrayList<>();
            
            for (Investment inv : investments) {
                Map<String, Object> iMap = new HashMap<>();
                iMap.put("ticker", inv.getType());
                iMap.put("shares", 1); // Mock
                iMap.put("val", String.format("$%.2f", inv.getAmount()));
                iMap.put("chg", String.format("+%.1f%%", inv.getExpectedReturnRate())); // Mock change
                result.add(iMap);
            }
            return ResponseEntity.ok(result);
        } catch (SQLException e) {
            return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/ai")
    public ResponseEntity<?> askAi(@RequestBody Map<String, Object> payload) {
        try {
            int userId = Integer.parseInt(payload.get("userId").toString());
            String query = (String) payload.get("query");
            
            String response = aiChatService.generateResponse(userId, query);
            return ResponseEntity.ok(Map.of("response", response));
        } catch (Exception e) {
            return ResponseEntity.status(500).body(Map.of("error", e.getMessage()));
        }
    }
}
