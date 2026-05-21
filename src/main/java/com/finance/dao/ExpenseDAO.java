package com.finance.dao;

import com.finance.model.Expense;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

@org.springframework.stereotype.Repository
public class ExpenseDAO {

    private final javax.sql.DataSource dataSource;

    @org.springframework.beans.factory.annotation.Autowired
    public ExpenseDAO(javax.sql.DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public boolean addExpense(Expense expense) throws SQLException {
        String query = "INSERT INTO expenses (user_id, date, amount, description, category, payment_mode) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = dataSource.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, expense.getUserId());
            pstmt.setDate(2, Date.valueOf(expense.getDate()));
            pstmt.setDouble(3, expense.getAmount());
            pstmt.setString(4, expense.getDescription());
            pstmt.setString(5, expense.getCategory());
            pstmt.setString(6, expense.getPaymentMode());

            return pstmt.executeUpdate() > 0;
        }
    }

    public List<Expense> getAllExpenses(int userId) throws SQLException {
        List<Expense> list = new ArrayList<>();
        String query = "SELECT * FROM expenses WHERE user_id = ?";
        try (Connection conn = dataSource.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                list.add(new Expense(
                        rs.getInt("expense_id"),
                        rs.getInt("user_id"),
                        rs.getDate("date").toLocalDate(),
                        rs.getDouble("amount"),
                        rs.getString("description"),
                        rs.getString("category"),
                        rs.getString("payment_mode")));
            }
        }
        return list;
    }
}
