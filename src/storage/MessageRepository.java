package storage;

import entities.Message;
import entities.MessageStatus;
import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class MessageRepository {

    public void save(Message msg) throws Exception {
        String sql = "INSERT INTO messages(id, sender_id, receiver_id, content, timestamp, status, deleted_for_sender, deleted_for_everyone, is_edited) VALUES(?, ?, ?, ?, ?, ?, ?, ?, ?)";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, msg.getMessageId());
            pstmt.setString(2, msg.getSenderId());
            pstmt.setString(3, msg.getReceiverId());
            pstmt.setString(4, msg.getContent());
            pstmt.setString(5, msg.getTimestamp().toString());
            pstmt.setString(6, msg.getStatus().name());
            pstmt.setBoolean(7, msg.isDeletedForSender());
            pstmt.setBoolean(8, msg.isDeletedForEveryone());
            pstmt.setBoolean(9, msg.isEdited());
            pstmt.executeUpdate();
        }
    }

    public void update(Message msg) throws Exception {
        String sql = "UPDATE messages SET content = ?, status = ?, deleted_for_sender = ?, deleted_for_everyone = ?, is_edited = ? WHERE id = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, msg.getContent());
            pstmt.setString(2, msg.getStatus().name());
            pstmt.setBoolean(3, msg.isDeletedForSender());
            pstmt.setBoolean(4, msg.isDeletedForEveryone());
            pstmt.setBoolean(5, msg.isEdited());
            pstmt.setString(6, msg.getMessageId());
            pstmt.executeUpdate();
        }
    }

    public Message findById(String id) throws Exception {
        String sql = "SELECT * FROM messages WHERE id = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, id);
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    Message msg = new Message(rs.getString("id"), rs.getString("sender_id"), rs.getString("receiver_id"), rs.getString("content"));
                    msg.setStatus(MessageStatus.valueOf(rs.getString("status")));
                    msg.setTimestamp(LocalDateTime.parse(rs.getString("timestamp")));
                    msg.setDeletedForSender(rs.getBoolean("deleted_for_sender"));
                    msg.setDeletedForEveryone(rs.getBoolean("deleted_for_everyone"));
                    msg.setEdited(rs.getBoolean("is_edited"));
                    return msg;
                }
            }
        }
        return null;
    }

    public List<Message> findByStatus(String status) throws Exception {
        List<Message> list = new ArrayList<>();
        String sql = "SELECT * FROM messages WHERE status = ?";
        try (Connection conn = DatabaseManager.getConnection();
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            pstmt.setString(1, status);
            try (ResultSet rs = pstmt.executeQuery()) {
                while (rs.next()) {
                    Message msg = new Message(rs.getString("id"), rs.getString("sender_id"), rs.getString("receiver_id"), rs.getString("content"));
                    msg.setStatus(MessageStatus.valueOf(rs.getString("status")));
                    msg.setTimestamp(LocalDateTime.parse(rs.getString("timestamp")));
                    msg.setDeletedForSender(rs.getBoolean("deleted_for_sender"));
                    msg.setDeletedForEveryone(rs.getBoolean("deleted_for_everyone"));
                    msg.setEdited(rs.getBoolean("is_edited"));
                    list.add(msg);
                }
            }
        }
        return list;
    }
}
