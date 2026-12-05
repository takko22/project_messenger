package messenger.dao;

import messenger.model.Room;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

public class RoomDao {
    private final Connection connection;

    public RoomDao(Connection connection) {
        this.connection = connection;
    }

    public Room createOrGetRoom(String name) throws SQLException {
        Optional<Room> existing = findByName(name);
        if (existing.isPresent()) {
            return existing.get();
        }

        String sql = "insert into rooms (name, created_at) values (?, ?)";
        LocalDateTime now = LocalDateTime.now();

        try (PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, name);
            stmt.setTimestamp(2, Timestamp.valueOf(now));
            stmt.executeUpdate();

            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    return new Room(keys.getInt(1), name, now);
                }
            }
        }

        throw new SQLException("Failed to create room");
    }

    public Optional<Room> findByName(String name) throws SQLException {
        String sql = "select id, name, created_at from rooms where name = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, name);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        }
        return Optional.empty();
    }

    public List<Room> listRooms() throws SQLException {
        List<Room> rooms = new ArrayList<>();
        String sql = "select id, name, created_at from rooms order by name asc";

        try (PreparedStatement stmt = connection.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                rooms.add(mapRow(rs));
            }
        }

        return rooms;
    }
    private Room mapRow(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        String name = rs.getString("name");
        Timestamp ts = rs.getTimestamp("created_at");
        LocalDateTime createdAt = ts != null ? ts.toLocalDateTime() : null;
        return new Room(id, name, createdAt);
    }
}