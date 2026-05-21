package com.finance.dao;

import com.finance.model.Asset;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

@Repository
public class AssetDAO {

    private final DataSource dataSource;

    @Autowired
    public AssetDAO(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public boolean addAsset(Asset asset) throws SQLException {
        String query = "INSERT INTO assets (user_id, asset_name, asset_type, value, change_rate, purchase_date, currency) VALUES (?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, asset.getUserId());
            pstmt.setString(2, asset.getAssetName());
            pstmt.setString(3, asset.getAssetType());
            pstmt.setDouble(4, asset.getValue());
            pstmt.setDouble(5, asset.getChangeRate());
            if (asset.getPurchaseDate() != null) {
                pstmt.setDate(6, Date.valueOf(asset.getPurchaseDate()));
            } else {
                pstmt.setNull(6, Types.DATE);
            }
            pstmt.setString(7, asset.getCurrency());

            return pstmt.executeUpdate() > 0;
        }
    }

    public List<Asset> getAssetsByUserId(int userId) throws SQLException {
        List<Asset> list = new ArrayList<>();
        String query = "SELECT * FROM assets WHERE user_id = ?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, userId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                list.add(new Asset(
                        rs.getInt("asset_id"),
                        rs.getInt("user_id"),
                        rs.getString("asset_name"),
                        rs.getString("asset_type"),
                        rs.getDouble("value"),
                        rs.getDouble("change_rate"),
                        rs.getDate("purchase_date") != null ? rs.getDate("purchase_date").toLocalDate() : null,
                        rs.getString("currency")
                ));
            }
        }
        return list;
    }
}
