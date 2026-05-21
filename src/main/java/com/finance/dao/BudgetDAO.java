package com.finance.dao;

import com.finance.model.Budget;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

@org.springframework.stereotype.Repository
public class BudgetDAO {

    private final javax.sql.DataSource dataSource;

    @org.springframework.beans.factory.annotation.Autowired
    public BudgetDAO(javax.sql.DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public boolean addBudget(Budget budget) throws SQLException {
        String query = "INSERT INTO budget (user_id, category, limit_amount, month, year) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = dataSource.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, budget.getUserId());
            pstmt.setString(2, budget.getCategory());
            pstmt.setDouble(3, budget.getLimitAmount());
            pstmt.setInt(4, budget.getMonth());
            pstmt.setInt(5, budget.getYear());

            return pstmt.executeUpdate() > 0;
        }
    }

    public List<Budget> getAllBudgets(int userId) throws SQLException {
        List<Budget> list = new ArrayList<>();
        String query = "SELECT * FROM budget WHERE user_id = ?";
        try (Connection conn = dataSource.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                list.add(new Budget(
                        rs.getInt("budget_id"),
                        rs.getInt("user_id"),
                        rs.getString("category"),
                        rs.getDouble("limit_amount"),
                        rs.getInt("month"),
                        rs.getInt("year")));
            }
        }
        return list;
    }

    public Budget getBudgetByCategory(int userId, String category, int month, int year) throws SQLException {
        String query = "SELECT * FROM budget WHERE user_id = ? AND category = ? AND month = ? AND year = ?";
        try (Connection conn = dataSource.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, userId);
            pstmt.setString(2, category);
            pstmt.setInt(3, month);
            pstmt.setInt(4, year);

            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return new Budget(
                        rs.getInt("budget_id"),
                        rs.getInt("user_id"),
                        rs.getString("category"),
                        rs.getDouble("limit_amount"),
                        rs.getInt("month"),
                        rs.getInt("year"));
            }
        }
        return null;
    }
}
