package messenger.dao;
import messenger.exception.UsernameTaken;
import messenger.model.User;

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

public class UserDao {
    private final Connection connection;

    public UserDao(Connection connection) {
        this.connection = connection;
    }

    public User register(String username, String passwordHash) throws SQLException, UsernameTaken {
        if (findByUsername(username).isPresent()) {
            throw new UsernameTaken(username);
        }

        String sql = "insert into users (username, password_hash, created_at) values (?, ?, ?)";
        LocalDateTime now = LocalDateTime.now();

        try (PreparedStatement stmt = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, username);
            stmt.setString(2, passwordHash);
            stmt.setTimestamp(3, Timestamp.valueOf(now));
            stmt.executeUpdate();

            try (ResultSet keys = stmt.getGeneratedKeys()) {
                if (keys.next()) {
                    int id = keys.getInt(1);
                    return new User(id, username, passwordHash, now);
                }
            }
        }

        throw new SQLException("Failed to insert user");
    }

    public Optional<User> findByUsername(String username) throws SQLException {
        String sql = "select id, username, password_hash, created_at from users where id = ?";
        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, username);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    return Optional.of(mapRow(rs));
                }
            }
        }
        return Optional.empty();
    }

    public List<String> listAllUsernames() throws SQLException {
        List<User> users = new ArrayList<>();
        String sql = "select id, username, password_hash, created_at from users order by username asc";

        try (PreparedStatement stmt = connection.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) {
                users.add(mapRow(rs));
            }
        }List<String> usernames = new ArrayList<>();
        for (int i = 0; i < users.size(); i++) {
            usernames.add(users.get(i).getUsername());
        }
        return usernames;
    }

    private User mapRow(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        String username = rs.getString("username");
        String passwordHash = rs.getString("password_hash");
        Timestamp ts = rs.getTimestamp("created_at");
        LocalDateTime createdAt = ts != null ? ts.toLocalDateTime() : null;
        return new User(id, username, passwordHash, createdAt);
    }

    public User authenticate(String username, String password) throws SQLException {
        String sql = "select id, username, password_hash from users where username = ?";

        try (PreparedStatement stmt = connection.prepareStatement(sql)) {
            stmt.setString(1, username);
            try (ResultSet rs = stmt.executeQuery()) {
                if (!rs.next()) {
                    return null;
                }
                String storedPassword = rs.getString("password_hash");
                if (!password.equals(storedPassword)) {
                    return null;
                }
                int id = rs.getInt("id");
                String dbUsername = rs.getString("username");
                return new User(id, dbUsername);
            }
        }
    }
}