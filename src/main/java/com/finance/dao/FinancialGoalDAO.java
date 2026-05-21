package com.finance.dao;

import com.finance.model.FinancialGoal;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.*;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

@Repository
public class FinancialGoalDAO {

    private final DataSource dataSource;

    @Autowired
    public FinancialGoalDAO(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public boolean saveGoal(FinancialGoal goal) throws SQLException {
        String query = "INSERT INTO financial_goals (user_id, goal_name, target_amount, current_amount, target_date, status) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, goal.getUserId());
            pstmt.setString(2, goal.getGoalName());
            pstmt.setDouble(3, goal.getTargetAmount());
            pstmt.setDouble(4, goal.getCurrentAmount());
            pstmt.setDate(5, Date.valueOf(goal.getTargetDate()));
            pstmt.setString(6, goal.getStatus());

            return pstmt.executeUpdate() > 0;
        }
    }

    public List<FinancialGoal> getGoalsByUserId(int userId) throws SQLException {
        List<FinancialGoal> list = new ArrayList<>();
        String query = "SELECT * FROM financial_goals WHERE user_id = ?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                list.add(new FinancialGoal(
                        rs.getInt("goal_id"),
                        rs.getInt("user_id"),
                        rs.getString("goal_name"),
                        rs.getDouble("target_amount"),
                        rs.getDouble("current_amount"),
                        rs.getDate("target_date").toLocalDate(),
                        rs.getString("status")
                ));
            }
        }
        return list;
    }
}
