package messenger.dao;

import messenger.db.Database;
import messenger.exception.UsernameTakenException;
import messenger.model.User;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.SQLIntegrityConstraintViolationException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.time.LocalDateTime;

public class UserDao {
    private final Database db;

    public UserDao(Database db) {
        this.db = db;
    }

    public User register(String username, String password) throws SQLException, UsernameTakenException {
        String sql = "INSERT INTO users (username, password, created_at) VALUES (?, ?, ?)";
        LocalDateTime now = LocalDateTime.now().withNano(0);

        try (Connection conn = db.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, username);
            stmt.setString(2, password);
            stmt.setTimestamp(3, Timestamp.valueOf(now));
            stmt.executeUpdate();

            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    return new User(keys.getInt(1), username, password, now);
                }
            }
        } catch (SQLIntegrityConstraintViolationException e) {
            throw new UsernameTakenException(username);
        }

        throw new SQLException("Failed to insert user");
    }
    public User findByUsername(String username) throws SQLException {
        String sql = "SELECT id, username, password, created_at FROM users WHERE username = ?";
        try (Connection conn = db.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, username);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }
        return null;
    }
    public User findById(int id) throws SQLException {
        String sql = "SELECT id, username, password, created_at FROM users WHERE id = ?";
        try (Connection conn = db.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        }return null;
    }

    public User checkLogin(String username, String password) throws SQLException {
        User user = findByUsername(username);
        if (user != null && user.getPassword().equals(password)) {
            return user;
        }
        return null;
    }
    private User mapRow(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        String username = rs.getString("username");
        String password = rs.getString("password");
        Timestamp ts = rs.getTimestamp("created_at");
        LocalDateTime createdAt = ts != null ? ts.toLocalDateTime() : null;
        return new User(id, username, password, createdAt);
    }
}