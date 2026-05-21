package com.finance.dao;

import com.finance.model.Account;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

@Repository
public class AccountDAO {

    private final DataSource dataSource;

    @Autowired
    public AccountDAO(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public boolean addAccount(Account account) throws SQLException {
        String query = "INSERT INTO accounts (user_id, account_name, account_type, balance, currency, bank_name) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, account.getUserId());
            pstmt.setString(2, account.getAccountName());
            pstmt.setString(3, account.getAccountType());
            pstmt.setDouble(4, account.getBalance());
            pstmt.setString(5, account.getCurrency());
            pstmt.setString(6, account.getBankName());

            return pstmt.executeUpdate() > 0;
        }
    }

    public List<Account> getAccountsByUserId(int userId) throws SQLException {
        List<Account> list = new ArrayList<>();
        String query = "SELECT * FROM accounts WHERE user_id = ?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                list.add(new Account(
                        rs.getInt("account_id"),
                        rs.getInt("user_id"),
                        rs.getString("account_name"),
                        rs.getString("account_type"),
                        rs.getDouble("balance"),
                        rs.getString("currency"),
                        rs.getString("bank_name")
                ));
            }
        }
        return list;
    }
}
