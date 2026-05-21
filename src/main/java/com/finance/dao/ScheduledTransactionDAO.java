package com.finance.dao;

import com.finance.model.ScheduledTransaction;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

@Repository
public class ScheduledTransactionDAO {

    private final DataSource dataSource;

    @Autowired
    public ScheduledTransactionDAO(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public boolean addScheduledTransaction(ScheduledTransaction st) throws SQLException {
        String query = "INSERT INTO scheduled_transactions (user_id, account_id, payee_id, category_id, amount, type, frequency, next_due_date, currency) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, st.getUserId());
            pstmt.setInt(2, st.getAccountId());
            pstmt.setInt(3, st.getPayeeId());
            pstmt.setInt(4, st.getCategoryId());
            pstmt.setDouble(5, st.getAmount());
            pstmt.setString(6, st.getType());
            pstmt.setString(7, st.getFrequency());
            if (st.getNextDueDate() != null) {
                pstmt.setDate(8, Date.valueOf(st.getNextDueDate()));
            } else {
                pstmt.setNull(8, Types.DATE);
            }
            pstmt.setString(9, st.getCurrency());

            return pstmt.executeUpdate() > 0;
        }
    }

    public List<ScheduledTransaction> getScheduledTransactionsByUserId(int userId) throws SQLException {
        List<ScheduledTransaction> list = new ArrayList<>();
        String query = "SELECT * FROM scheduled_transactions WHERE user_id = ?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                list.add(new ScheduledTransaction(
                        rs.getInt("schedule_id"),
                        rs.getInt("user_id"),
                        rs.getInt("account_id"),
                        rs.getInt("payee_id"),
                        rs.getInt("category_id"),
                        rs.getDouble("amount"),
                        rs.getString("type"),
                        rs.getString("frequency"),
                        rs.getDate("next_due_date") != null ? rs.getDate("next_due_date").toLocalDate() : null,
                        rs.getString("currency")
                ));
            }
        }
        return list;
    }
}
