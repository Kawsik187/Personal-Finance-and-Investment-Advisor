package com.finance.dao;

import com.finance.model.Insight;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

@Repository
public class InsightDAO {

    private final DataSource dataSource;

    @Autowired
    public InsightDAO(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public boolean saveInsight(Insight insight) throws SQLException {
        String query = "INSERT INTO insights (user_id, insight_type, message, action_item, date_generated, is_read) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, insight.getUserId());
            pstmt.setString(2, insight.getInsightType());
            pstmt.setString(3, insight.getMessage());
            pstmt.setString(4, insight.getActionItem());
            pstmt.setDate(5, Date.valueOf(insight.getDateGenerated()));
            pstmt.setBoolean(6, insight.isRead());

            return pstmt.executeUpdate() > 0;
        }
    }

    public List<Insight> getInsightsByUserId(int userId) throws SQLException {
        List<Insight> list = new ArrayList<>();
        String query = "SELECT * FROM insights WHERE user_id = ? ORDER BY date_generated DESC";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                list.add(new Insight(
                        rs.getInt("insight_id"),
                        rs.getInt("user_id"),
                        rs.getString("insight_type"),
                        rs.getString("message"),
                        rs.getString("action_item"),
                        rs.getDate("date_generated").toLocalDate(),
                        rs.getBoolean("is_read")
                ));
            }
        }
        return list;
    }
}
