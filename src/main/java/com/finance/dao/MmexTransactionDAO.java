package com.finance.dao;

import com.finance.model.MmexTransaction;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

@Repository
public class MmexTransactionDAO {

    private final DataSource dataSource;

    @Autowired
    public MmexTransactionDAO(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public boolean addTransaction(MmexTransaction tx) throws SQLException {
        String query = "INSERT INTO mmex_transactions (user_id, account_id, payee_id, category_id, date, amount, type, status, notes, currency) VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, tx.getUserId());
            pstmt.setInt(2, tx.getAccountId());
            pstmt.setInt(3, tx.getPayeeId());
            pstmt.setInt(4, tx.getCategoryId());
            if (tx.getDate() != null) {
                pstmt.setDate(5, Date.valueOf(tx.getDate()));
            } else {
                pstmt.setNull(5, Types.DATE);
            }
            pstmt.setDouble(6, tx.getAmount());
            pstmt.setString(7, tx.getType());
            pstmt.setString(8, tx.getStatus());
            pstmt.setString(9, tx.getNotes());
            pstmt.setString(10, tx.getCurrency());

            return pstmt.executeUpdate() > 0;
        }
    }

    public List<MmexTransaction> getTransactionsByUserId(int userId) throws SQLException {
        List<MmexTransaction> list = new ArrayList<>();
        String query = "SELECT * FROM mmex_transactions WHERE user_id = ? ORDER BY date DESC, transaction_id DESC";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                String dateStr = rs.getString("date");
                java.time.LocalDate localDate = null;
                if (dateStr != null) {
                    try {
                        if (dateStr.matches("\\d+")) {
                            localDate = java.time.Instant.ofEpochMilli(Long.parseLong(dateStr))
                                    .atZone(java.time.ZoneId.systemDefault()).toLocalDate();
                        } else {
                            localDate = java.time.LocalDate.parse(dateStr.substring(0, 10));
                        }
                    } catch (Exception e) {
                        // fallback or log
                    }
                }

                list.add(new MmexTransaction(
                        rs.getInt("transaction_id"),
                        rs.getInt("user_id"),
                        rs.getInt("account_id"),
                        rs.getInt("payee_id"),
                        rs.getInt("category_id"),
                        localDate,
                        rs.getDouble("amount"),
                        rs.getString("type"),
                        rs.getString("status"),
                        rs.getString("notes"),
                        rs.getString("currency")
                ));
            }
        }
        return list;
    }
}
