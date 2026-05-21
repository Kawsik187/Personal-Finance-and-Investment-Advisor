package com.finance.ui;

import com.finance.dao.BudgetDAO;
import com.finance.dao.ExpenseDAO;
import com.finance.dao.IncomeDAO;
import com.finance.dao.InvestmentDAO;
import com.finance.model.Budget;
import com.finance.model.Expense;
import com.finance.model.Income;
import com.finance.model.Investment;
import com.finance.model.User;
import com.finance.service.AdvisorService;
import com.finance.service.ReportService;
import org.jfree.chart.ChartPanel;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.List;

public class DashboardFrame extends JFrame {
    private User currentUser;
    private IncomeDAO incomeDAO;
    private ExpenseDAO expenseDAO;
    private BudgetDAO budgetDAO;
    private InvestmentDAO investmentDAO;
    private AdvisorService advisorService;
    private ReportService reportService;

    // UI Components
    private JTextArea advisorArea;
    private JPanel reportsPanel;
    private JTable budgetTable;
    private JTable investmentTable;

    public DashboardFrame(User user) {
        this.currentUser = user;
        this.incomeDAO = com.finance.util.SpringContext.getBean(IncomeDAO.class);
        this.expenseDAO = com.finance.util.SpringContext.getBean(ExpenseDAO.class);
        this.budgetDAO = com.finance.util.SpringContext.getBean(BudgetDAO.class);
        this.investmentDAO = com.finance.util.SpringContext.getBean(InvestmentDAO.class);
        this.advisorService = com.finance.util.SpringContext.getBean(AdvisorService.class);
        this.reportService = com.finance.util.SpringContext.getBean(ReportService.class);

        setTitle("Personal Finance Dashboard - " + user.getName());
        setSize(1000, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        JTabbedPane tabbedPane = new JTabbedPane();

        tabbedPane.addTab("Overview", createOverviewPanel());
        tabbedPane.addTab("AI Advisor", new AdvisorPanel(currentUser));
        tabbedPane.addTab("Budgets", createBudgetPanel());
        tabbedPane.addTab("Investments", createInvestmentPanel());
        tabbedPane.addTab("Reports", createReportPanel());

        add(tabbedPane);

        // Add global padding
        ((JComponent) getContentPane()).setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
    }

    private JPanel createOverviewPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        // Header
        JPanel headerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        // headerPanel.setBackground(new Color(60, 63, 65)); // Let LaF handle it
        JLabel title = new JLabel("Financial Overview");
        // title.setForeground(Color.WHITE); // Let LaF handle it
        title.setFont(new Font("Segoe UI", Font.BOLD, 24));
        headerPanel.setBorder(BorderFactory.createEmptyBorder(10, 0, 20, 0));
        headerPanel.add(title);
        panel.add(headerPanel, BorderLayout.NORTH);

        // Advisor Area
        advisorArea = new JTextArea();
        advisorArea.setEditable(false);
        advisorArea.setFont(new Font("Consolas", Font.PLAIN, 15));
        advisorArea.setLineWrap(true);
        advisorArea.setWrapStyleWord(true);
        advisorArea.setMargin(new Insets(15, 15, 15, 15));
        panel.add(new JScrollPane(advisorArea), BorderLayout.CENTER);

        // Buttons
        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 20)); // Add gap between buttons
        JButton refreshBtn = new JButton("Refresh Advice");
        JButton addIncomeBtn = new JButton("Add Income");
        JButton addExpenseBtn = new JButton("Add Expense");

        // Make buttons larger
        Dimension btnSize = new Dimension(150, 40);
        refreshBtn.setPreferredSize(btnSize);
        addIncomeBtn.setPreferredSize(btnSize);
        addExpenseBtn.setPreferredSize(btnSize);

        btnPanel.add(refreshBtn);
        btnPanel.add(addIncomeBtn);
        btnPanel.add(addExpenseBtn);
        panel.add(btnPanel, BorderLayout.SOUTH);

        refreshBtn.addActionListener(e -> refreshAdvisor());
        addIncomeBtn.addActionListener(e -> showAddIncomeDialog());
        addExpenseBtn.addActionListener(e -> showAddExpenseDialog());

        refreshAdvisor();
        return panel;
    }

    private void refreshAdvisor() {
        String advice = advisorService.generateFinancialAdvice(currentUser.getUserId());
        advisorArea.setText(advice);
    }

    private JPanel createBudgetPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        DefaultTableModel model = new DefaultTableModel(new String[] { "Category", "Limit", "Month", "Year" }, 0);
        budgetTable = new JTable(model);
        budgetTable.setRowHeight(30);
        budgetTable.setShowGrid(true);
        budgetTable.setFillsViewportHeight(true);
        panel.add(new JScrollPane(budgetTable), BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 20));
        JButton addBudgetBtn = new JButton("Set Budget");
        JButton refreshBtn = new JButton("Refresh List");

        Dimension btnSize = new Dimension(150, 40);
        addBudgetBtn.setPreferredSize(btnSize);
        refreshBtn.setPreferredSize(btnSize);

        btnPanel.add(addBudgetBtn);
        btnPanel.add(refreshBtn);
        panel.add(btnPanel, BorderLayout.SOUTH);

        addBudgetBtn.addActionListener(e -> showAddBudgetDialog());
        refreshBtn.addActionListener(e -> loadBudgets());

        loadBudgets();
        return panel;
    }

    private void loadBudgets() {
        try {
            DefaultTableModel model = (DefaultTableModel) budgetTable.getModel();
            model.setRowCount(0);
            List<Budget> budgets = budgetDAO.getAllBudgets(currentUser.getUserId());
            for (Budget b : budgets) {
                model.addRow(new Object[] { b.getCategory(), b.getLimitAmount(), b.getMonth(), b.getYear() });
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void showAddBudgetDialog() {
        JTextField catField = new JTextField();
        JTextField limitField = new JTextField();
        JTextField monthField = new JTextField(String.valueOf(LocalDate.now().getMonthValue()));
        JTextField yearField = new JTextField(String.valueOf(LocalDate.now().getYear()));

        Object[] message = { "Category:", catField, "Limit Amount:", limitField, "Month (1-12):", monthField, "Year:",
                yearField };
        if (JOptionPane.showConfirmDialog(this, message, "Set Budget",
                JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            try {
                Budget b = new Budget(currentUser.getUserId(), catField.getText(),
                        Double.parseDouble(limitField.getText()), Integer.parseInt(monthField.getText()),
                        Integer.parseInt(yearField.getText()));
                budgetDAO.addBudget(b);
                loadBudgets();
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
            }
        }
    }

    private JPanel createInvestmentPanel() {
        JPanel panel = new JPanel(new BorderLayout());

        DefaultTableModel model = new DefaultTableModel(
                new String[] { "Type", "Amount", "Start Date", "Risk", "Return %" }, 0);
        investmentTable = new JTable(model);
        investmentTable.setRowHeight(30);
        investmentTable.setShowGrid(true);
        investmentTable.setFillsViewportHeight(true);
        panel.add(new JScrollPane(investmentTable), BorderLayout.CENTER);

        JPanel btnPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 20));
        JButton addInvBtn = new JButton("Add Investment");
        JButton refreshBtn = new JButton("Refresh List");

        Dimension btnSize = new Dimension(150, 40);
        addInvBtn.setPreferredSize(btnSize);
        refreshBtn.setPreferredSize(btnSize);

        btnPanel.add(addInvBtn);
        btnPanel.add(refreshBtn);
        panel.add(btnPanel, BorderLayout.SOUTH);

        addInvBtn.addActionListener(e -> showAddInvestmentDialog());
        refreshBtn.addActionListener(e -> loadInvestments());

        loadInvestments();
        return panel;
    }

    private void loadInvestments() {
        try {
            DefaultTableModel model = (DefaultTableModel) investmentTable.getModel();
            model.setRowCount(0);
            List<Investment> investments = investmentDAO.getAllInvestments(currentUser.getUserId());
            for (Investment i : investments) {
                model.addRow(new Object[] { i.getType(), i.getAmount(), i.getStartDate(), i.getRiskLevel(),
                        i.getExpectedReturnRate() });
            }
        } catch (SQLException e) {
            e.printStackTrace();
        }
    }

    private void showAddInvestmentDialog() {
        JTextField typeField = new JTextField();
        JTextField amountField = new JTextField();
        JTextField riskField = new JTextField();
        JTextField returnField = new JTextField();

        Object[] message = { "Type (Stock/FD/etc):", typeField, "Amount:", amountField, "Risk (Low/High):", riskField,
                "Expected Return %:", returnField };
        if (JOptionPane.showConfirmDialog(this, message, "Add Investment",
                JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            try {
                Investment inv = new Investment(currentUser.getUserId(), typeField.getText(),
                        Double.parseDouble(amountField.getText()), LocalDate.now(), riskField.getText(),
                        Double.parseDouble(returnField.getText()));
                investmentDAO.addInvestment(inv);
                loadInvestments();
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Error: " + e.getMessage());
            }
        }
    }

    private JPanel createReportPanel() {
        reportsPanel = new JPanel(new GridLayout(1, 2, 20, 0));
        reportsPanel.setBorder(BorderFactory.createEmptyBorder(20, 10, 20, 10));
        JButton refreshBtn = new JButton("Load Reports");
        refreshBtn.setPreferredSize(new Dimension(150, 40));
        refreshBtn.addActionListener(e -> loadReports());

        JPanel mainPanel = new JPanel(new BorderLayout());

        JPanel btnWrapper = new JPanel(new FlowLayout(FlowLayout.CENTER));
        btnWrapper.add(refreshBtn);

        mainPanel.add(reportsPanel, BorderLayout.CENTER);
        mainPanel.add(btnWrapper, BorderLayout.SOUTH);

        return mainPanel;
    }

    private void loadReports() {
        reportsPanel.removeAll();
        reportsPanel.add(new ChartPanel(reportService.generateExpensePieChart(currentUser.getUserId())));
        reportsPanel.add(new ChartPanel(reportService.generateIncomeVsExpenseBarChart(currentUser.getUserId())));
        reportsPanel.revalidate();
        reportsPanel.repaint();
    }

    private void showAddIncomeDialog() {
        JTextField amountField = new JTextField();
        JTextField sourceField = new JTextField();
        JTextField typeField = new JTextField(); // Salary, etc

        Object[] message = { "Amount:", amountField, "Source:", sourceField, "Type (e.g. Salary):", typeField };

        if (JOptionPane.showConfirmDialog(this, message, "Add Income",
                JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            try {
                double amount = Double.parseDouble(amountField.getText());
                Income income = new Income(currentUser.getUserId(), LocalDate.now(), amount, "Income Entry",
                        sourceField.getText(), typeField.getText());
                incomeDAO.addIncome(income);
                refreshAdvisor();
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Error adding income: " + e.getMessage());
            }
        }
    }

    private void showAddExpenseDialog() {
        JTextField amountField = new JTextField();
        JTextField descField = new JTextField();
        JTextField categoryField = new JTextField();
        JTextField modeField = new JTextField(); // Cash/Card

        Object[] message = { "Amount:", amountField, "Description:", descField, "Category:", categoryField,
                "Payment Mode:", modeField };

        if (JOptionPane.showConfirmDialog(this, message, "Add Expense",
                JOptionPane.OK_CANCEL_OPTION) == JOptionPane.OK_OPTION) {
            try {
                double amount = Double.parseDouble(amountField.getText());
                Expense expense = new Expense(currentUser.getUserId(), LocalDate.now(), amount, descField.getText(),
                        categoryField.getText(), modeField.getText());
                expenseDAO.addExpense(expense);
                refreshAdvisor();
            } catch (Exception e) {
                JOptionPane.showMessageDialog(this, "Error adding expense: " + e.getMessage());
            }
        }
    }
}
