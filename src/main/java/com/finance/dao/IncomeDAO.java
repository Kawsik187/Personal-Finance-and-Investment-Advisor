package com.finance.dao;

import com.finance.model.Income;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

@org.springframework.stereotype.Repository
public class IncomeDAO {

    private final javax.sql.DataSource dataSource;

    @org.springframework.beans.factory.annotation.Autowired
    public IncomeDAO(javax.sql.DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public boolean addIncome(Income income) throws SQLException {
        String query = "INSERT INTO income (user_id, date, amount, description, source, income_type) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = dataSource.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, income.getUserId());
            pstmt.setDate(2, Date.valueOf(income.getDate()));
            pstmt.setDouble(3, income.getAmount());
            pstmt.setString(4, income.getDescription());
            pstmt.setString(5, income.getSource());
            pstmt.setString(6, income.getIncomeType());

            return pstmt.executeUpdate() > 0;
        }
    }

    public List<Income> getAllIncome(int userId) throws SQLException {
        List<Income> list = new ArrayList<>();
        String query = "SELECT * FROM income WHERE user_id = ?";
        try (Connection conn = dataSource.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                list.add(new Income(
                        rs.getInt("income_id"),
                        rs.getInt("user_id"),
                        rs.getDate("date").toLocalDate(),
                        rs.getDouble("amount"),
                        rs.getString("description"),
                        rs.getString("source"),
                        rs.getString("income_type")));
            }
        }
        return list;
    }
}
