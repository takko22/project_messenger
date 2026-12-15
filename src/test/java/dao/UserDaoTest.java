package dao;
import messenger.db.Database;
import messenger.dao.UserDao;
import messenger.exception.UsernameTakenException;
import messenger.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import static org.junit.jupiter.api.Assertions.*;
class UserDaoTest {
    private Database db;
    private UserDao userDao;

    private static String resolveDbPassword() {
        String env = System.getenv("DB_PASSWORD");
        return (env != null && !env.isEmpty()) ? env : "Dadiani34!";
    }

    @BeforeEach
    void setUp() throws SQLException {
        db = new Database("jdbc:mysql://localhost:3306/messenger_test", "root", resolveDbPassword());
        userDao = new UserDao(db);

        try (Connection conn = db.getConnection(); Statement st = conn.createStatement()) {
            st.executeUpdate("DELETE FROM messages");
            st.executeUpdate("DELETE FROM users");
            st.executeUpdate("DELETE FROM rooms WHERE name <> 'general'");
        }
    }

    @Test
    void registerFindAndCheckLoginWorkAsExpected() throws SQLException, UsernameTakenException {
        User created = userDao.register("luka", "1234");
        assertTrue(created.getId() > 0);
        assertEquals("luka", created.getUsername());
        assertNotNull(created.getCreatedAt());

        assertThrows(UsernameTakenException.class, () -> userDao.register("luka", "9999"));
        assertNull(userDao.findByUsername("nobody"));
        assertNotNull(userDao.checkLogin("luka", "1234"));
        assertNull(userDao.checkLogin("luka", "wrong"));
        assertNull(userDao.checkLogin("nobody", "1234"));
    }
}