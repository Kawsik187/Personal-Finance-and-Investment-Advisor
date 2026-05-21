package com.finance.dao;

import com.finance.model.Investment;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

@org.springframework.stereotype.Repository
public class InvestmentDAO {

    private final javax.sql.DataSource dataSource;

    @org.springframework.beans.factory.annotation.Autowired
    public InvestmentDAO(javax.sql.DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public boolean addInvestment(Investment investment) throws SQLException {
        String query = "INSERT INTO investment (user_id, type, amount, start_date, risk_level, expected_return_rate) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = dataSource.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, investment.getUserId());
            pstmt.setString(2, investment.getType());
            pstmt.setDouble(3, investment.getAmount());
            pstmt.setDate(4, Date.valueOf(investment.getStartDate()));
            pstmt.setString(5, investment.getRiskLevel());
            pstmt.setDouble(6, investment.getExpectedReturnRate());

            return pstmt.executeUpdate() > 0;
        }
    }

    public List<Investment> getAllInvestments(int userId) throws SQLException {
        List<Investment> list = new ArrayList<>();
        String query = "SELECT * FROM investment WHERE user_id = ?";
        try (Connection conn = dataSource.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                list.add(new Investment(
                        rs.getInt("investment_id"),
                        rs.getInt("user_id"),
                        rs.getString("type"),
                        rs.getDouble("amount"),
                        rs.getDate("start_date").toLocalDate(),
                        rs.getString("risk_level"),
                        rs.getDouble("expected_return_rate")));
            }
        }
        return list;
    }
}
