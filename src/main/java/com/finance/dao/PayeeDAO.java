package com.finance.dao;

import com.finance.model.Payee;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

@Repository
public class PayeeDAO {

    private final DataSource dataSource;

    @Autowired
    public PayeeDAO(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public boolean addPayee(Payee payee) throws SQLException {
        String query = "INSERT INTO payees (user_id, name, notes) VALUES (?, ?, ?)";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, payee.getUserId());
            pstmt.setString(2, payee.getName());
            pstmt.setString(3, payee.getNotes());

            return pstmt.executeUpdate() > 0;
        }
    }

    public List<Payee> getPayeesByUserId(int userId) throws SQLException {
        List<Payee> list = new ArrayList<>();
        String query = "SELECT * FROM payees WHERE user_id = ?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                list.add(new Payee(
                        rs.getInt("payee_id"),
                        rs.getInt("user_id"),
                        rs.getString("name"),
                        rs.getString("notes")
                ));
            }
        }
        return list;
    }
}
