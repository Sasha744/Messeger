package storage;

import entities.AuditLog;
import java.sql.*;

public class AuditRepository {
    public void save(AuditLog log) throws Exception {
        String sql = "INSERT INTO audit_logs(id, message_id, action, old_content, timestamp) VALUES(?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, log.getAuditId());
            pstmt.setString(2, log.getMessageId());
            pstmt.setString(3, log.getAction());
            pstmt.setString(4, log.getOldContent());
            pstmt.setString(5, log.getTimestamp().toString());
            pstmt.executeUpdate();
        }
    }
}