package com.finance.dao;

import com.finance.model.Category;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

@Repository
public class CategoryDAO {

    private final DataSource dataSource;

    @Autowired
    public CategoryDAO(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public boolean addCategory(Category category) throws SQLException {
        String query = "INSERT INTO categories (user_id, name, type, parent_category_id) VALUES (?, ?, ?, ?)";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, category.getUserId());
            pstmt.setString(2, category.getName());
            pstmt.setString(3, category.getType());
            if (category.getParentCategoryId() != null) {
                pstmt.setInt(4, category.getParentCategoryId());
            } else {
                pstmt.setNull(4, Types.INTEGER);
            }

            return pstmt.executeUpdate() > 0;
        }
    }

    public List<Category> getCategoriesByUserId(int userId) throws SQLException {
        List<Category> list = new ArrayList<>();
        String query = "SELECT * FROM categories WHERE user_id = ?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                list.add(new Category(
                        rs.getInt("category_id"),
                        rs.getInt("user_id"),
                        rs.getString("name"),
                        rs.getString("type"),
                        rs.getObject("parent_category_id") != null ? rs.getInt("parent_category_id") : null
                ));
            }
        }
        return list;
    }
}
