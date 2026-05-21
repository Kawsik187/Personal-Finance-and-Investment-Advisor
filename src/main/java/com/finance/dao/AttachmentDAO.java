package com.finance.dao;

import com.finance.model.Attachment;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Repository;

import javax.sql.DataSource;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

@Repository
public class AttachmentDAO {

    private final DataSource dataSource;

    @Autowired
    public AttachmentDAO(DataSource dataSource) {
        this.dataSource = dataSource;
    }

    public boolean addAttachment(Attachment attachment) throws SQLException {
        String query = "INSERT INTO attachments (user_id, ref_type, ref_id, file_path, file_name, upload_date) VALUES (?, ?, ?, ?, ?, ?)";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, attachment.getUserId());
            pstmt.setString(2, attachment.getRefType());
            pstmt.setInt(3, attachment.getRefId());
            pstmt.setString(4, attachment.getFilePath());
            pstmt.setString(5, attachment.getFileName());
            if (attachment.getUploadDate() != null) {
                pstmt.setDate(6, Date.valueOf(attachment.getUploadDate()));
            } else {
                pstmt.setNull(6, Types.DATE);
            }

            return pstmt.executeUpdate() > 0;
        }
    }

    public List<Attachment> getAttachmentsByRefIdAndType(int userId, String refType, int refId) throws SQLException {
        List<Attachment> list = new ArrayList<>();
        String query = "SELECT * FROM attachments WHERE user_id = ? AND ref_type = ? AND ref_id = ?";
        try (Connection conn = dataSource.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(query)) {

            pstmt.setInt(1, userId);
            pstmt.setString(2, refType);
            pstmt.setInt(3, refId);
            ResultSet rs = pstmt.executeQuery();
            while (rs.next()) {
                list.add(new Attachment(
                        rs.getInt("attachment_id"),
                        rs.getInt("user_id"),
                        rs.getString("ref_type"),
                        rs.getInt("ref_id"),
                        rs.getString("file_path"),
                        rs.getString("file_name"),
                        rs.getDate("upload_date") != null ? rs.getDate("upload_date").toLocalDate() : null
                ));
            }
        }
        return list;
    }
}
