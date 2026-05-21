package com.finance.dao;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

import com.finance.model.User;

@org.springframework.stereotype.Repository
public class UserDAO implements GenericDAO<User> {

    private final javax.sql.DataSource dataSource;

    @org.springframework.beans.factory.annotation.Autowired
    public UserDAO(javax.sql.DataSource dataSource) {
        this.dataSource = dataSource;
    }

    @Override
    public boolean add(User user) throws SQLException {
        String query = "INSERT INTO users (name, email, password, mobile) VALUES (?, ?, ?, ?)";
        try (Connection conn = dataSource.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setString(1, user.getName());
            pstmt.setString(2, user.getEmail());
            pstmt.setString(3, user.getPassword());
            pstmt.setString(4, user.getMobile());

            return pstmt.executeUpdate() > 0;
        }
    }

    public User login(String email, String password) throws SQLException {
        String query = "SELECT user_id, name, email, password, mobile FROM users WHERE email = ? AND password = ?";
        try (Connection conn = dataSource.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setString(1, email);
            pstmt.setString(2, password);

            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return new User(
                        rs.getInt("user_id"),
                        rs.getString("name"),
                        rs.getString("email"),
                        rs.getString("password"),
                        rs.getString("mobile"));
            }
        }
        return null;
    }

    public User getByEmail(String email) throws SQLException {
        String query = "SELECT user_id, name, email, password, mobile FROM users WHERE email = ?";
        try (Connection conn = dataSource.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(query)) {
            pstmt.setString(1, email);
            ResultSet rs = pstmt.executeQuery();
            if (rs.next()) {
                return new User(
                        rs.getInt("user_id"),
                        rs.getString("name"),
                        rs.getString("email"),
                        rs.getString("password"),
                        rs.getString("mobile"));
            }
        }
        return null;
    }

    public User getOrCreateGoogleUser(String name, String email) throws SQLException {
        User existing = getByEmail(email);
        if (existing != null) {
            return existing;
        }

        String insert = "INSERT INTO users (name, email, password, mobile) VALUES (?, ?, ?, ?)";
        try (Connection conn = dataSource.getConnection();
                PreparedStatement pstmt = conn.prepareStatement(insert, Statement.RETURN_GENERATED_KEYS)) {
            pstmt.setString(1, name);
            pstmt.setString(2, email);
            pstmt.setString(3, "google_oauth");
            pstmt.setString(4, "");
            pstmt.executeUpdate();

            try (ResultSet keys = pstmt.getGeneratedKeys()) {
                if (keys.next()) {
                    return new User(keys.getInt(1), name, email, "google_oauth", "");
                }
            }
        }

        return getByEmail(email);
    }

    @Override
    public User getById(int id) throws SQLException {
        // Implementation left for brevity
        return null;
    }

    @Override
    public List<User> getAll() throws SQLException {
        // Implementation left for brevity
        return new ArrayList<>();
    }

    @Override
    public boolean update(User user) throws SQLException {
        // Implementation left for brevity
        return false;
    }

    @Override
    public boolean delete(int id) throws SQLException {
        // Implementation left for brevity
        return false;
    }
}
