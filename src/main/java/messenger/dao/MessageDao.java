package messenger.dao;

import messenger.db.Database;
import messenger.model.Message;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class MessageDao {
    private final Database db;

    public MessageDao(Database db) {
        this.db = db;
    }

    public Message saveRoomMessage(int senderId, int roomId, String text) throws SQLException {
        String sql = "INSERT INTO messages (sender_id, room_id, text, sent_at) VALUES (?, ?, ?, ?)";
        LocalDateTime now = LocalDateTime.now().withNano(0);

        try (Connection conn = db.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, senderId);
            stmt.setInt(2, roomId);
            stmt.setString(3, text);
            stmt.setTimestamp(4, Timestamp.valueOf(now));
            stmt.executeUpdate();

            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    return findById(keys.getInt(1));
                }
            }
        }

        throw new SQLException("Failed to save room message");
    }

    public Message savePrivateMessage(int senderId, int receiverId, String text) throws SQLException {
        String sql = "INSERT INTO messages (sender_id, receiver_id, text, sent_at) VALUES (?, ?, ?, ?)";
        LocalDateTime now = LocalDateTime.now().withNano(0);

        try (Connection conn = db.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, senderId);
            stmt.setInt(2, receiverId);
            stmt.setString(3, text);
            stmt.setTimestamp(4, Timestamp.valueOf(now));
            stmt.executeUpdate();

            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    return findById(keys.getInt(1));
                }
            }
        }

        throw new SQLException("Failed to save private message");
    }public Message findById(int id) throws SQLException {
        String sql = "SELECT m.id, m.sender_id, u.username, m.room_id, m.receiver_id, m.text, m.sent_at "
                + "FROM messages m "
                + "JOIN users u ON m.sender_id = u.id "
                + "WHERE m.id = ?";

        try (Connection conn = db.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }

    public List<Message> findLastInRoom(int roomId, int limit) throws SQLException {
        List<Message> result = new ArrayList<>();
        String sql = "SELECT m.id, m.sender_id, u.username, m.room_id, m.receiver_id, m.text, m.sent_at "
                + "FROM messages m "
                + "JOIN users u ON m.sender_id = u.id "
                + "WHERE m.room_id = ? "
                + "ORDER BY m.id DESC "
                + "LIMIT ?";

        try (Connection conn = db.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, roomId);
            stmt.setInt(2, limit);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    result.add(mapRow(rs));
                }
            }
        }Collections.reverse(result);
        return result;
    }

    public int count() throws SQLException {
        String sql = "SELECT COUNT(*) FROM messages";
        try (Connection conn = db.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            if (rs.next()) {
                return rs.getInt(1);
            }
        }
        return 0;
    }

    private Message mapRow(ResultSet rs) throws SQLException {int id = rs.getInt("id");
        int senderId = rs.getInt("sender_id");
        String senderName = rs.getString("username");
        Integer roomId = rs.getObject("room_id", Integer.class);
        Integer receiverId = rs.getObject("receiver_id", Integer.class);
        String text = rs.getString("text");
        Timestamp ts = rs.getTimestamp("sent_at");
        LocalDateTime sentAt = ts != null ? ts.toLocalDateTime() : null;
        return new Message(id, senderId, senderName, roomId, receiverId, text, sentAt);
    }
}