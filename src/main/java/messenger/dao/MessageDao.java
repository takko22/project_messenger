package messenger.dao;
import messenger.model.Message;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class MessageDao {
    private final Connection connection;

    public MessageDao(Connection connection) {
        this.connection = connection;
    }

    public Message saveMessage(int roomId, int senderId, String senderUsername, String content) throws SQLException {
        String sql = "insert into messages (room_id, sender_id, content, sent_at) values (?, ?, ?, ?)";
        LocalDateTime now = LocalDateTime.now();

        try (PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, roomId);
            stmt.setInt(2, senderId);
            stmt.setString(3, content);
            stmt.setTimestamp(4, Timestamp.valueOf(now));
            stmt.executeUpdate();

            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    return new Message(id, senderId, senderUsername, roomId, null, content, now);
                }
            }
        }

        throw new SQLException("Failed to save message");
    }

    public List<Message> getHistory(int roomId, int limit) throws SQLException {
        List<Message> result = new ArrayList<>();
        String sql = "select m.id, m.room_id, m.sender_id, u.username, m.content, m.sent_at "
                + "from messages m "
                + "join users u on m.sender_id = u.id "
                + "where m.room_id = ? "
                + "order by m.sent_at asc "
                + "limit ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setInt(1, roomId);
            stmt.setInt(2, limit);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    result.add(mapRow(rs));
                }
            }
        }

        return result;
    }

    private Message mapRow(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        int roomId = rs.getInt("room_id");
        int senderId = rs.getInt("sender_id");
        String senderUsername = rs.getString("username");
        String content = rs.getString("content");
        Timestamp ts = rs.getTimestamp("sent_at");
        LocalDateTime sentAt = ts != null ? ts.toLocalDateTime() : null;
        return new Message(id, senderId, senderUsername, roomId, null, content, sentAt);
    }

    public Message saveDirectMessage(int senderId, String senderUsername, int receiverId, String text) throws SQLException {
        String sql = "insert into messages (sender_id, receiver_id, content, sent_at) values (?, ?, ?, ?)";
        LocalDateTime now = LocalDateTime.now();

        try (PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, senderId);
            stmt.setInt(2, receiverId);
            stmt.setString(3, text);
            stmt.setTimestamp(4, Timestamp.valueOf(now));
            stmt.executeUpdate();

            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    int messageId = keys.getInt(1);
                    return new Message(messageId, senderId, senderUsername, null, receiverId, text, now);
                }
            }
        }

        throw new SQLException("Failed to save direct messagee");
    }
}