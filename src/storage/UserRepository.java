package storage;

import entities.User;
import java.sql.*;

public class UserRepository {
    public void save(User user) throws Exception {
        String sql = "INSERT OR IGNORE INTO users(id, username, is_online) VALUES(?, ?, ?)";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, user.getUserId());
            pstmt.setString(2, user.getUsername());
            pstmt.setBoolean(3, user.isOnline());
            pstmt.executeUpdate();
        }
    }

    public boolean userExists(String userId) throws Exception {
        String sql = "SELECT 1 FROM users WHERE id = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, userId);
            try (ResultSet rs = pstmt.executeQuery()) {
                return rs.next();
            }
        }
    }

    public boolean isUserOnline(String userId) throws Exception {
        String sql = "SELECT is_online FROM users WHERE id = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, userId);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    return rs.getBoolean("is_online");
                }
            }
        }
        return false;
    }

    public void setOnlineStatus(String userId, boolean isOnline) throws Exception {
        String sql = "UPDATE users SET is_online = ? WHERE id = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setBoolean(1, isOnline);
            pstmt.setString(2, userId);
            pstmt.executeUpdate();
        }
    }
}