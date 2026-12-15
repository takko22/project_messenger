package dao;
import messenger.dao.UserDao;
import messenger.db.Database;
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

    @BeforeEach
    void setUp() throws SQLException {
        db = new Database("jdbc:mysql://localhost:3306/messenger_test", "root", "");
        userDao = new UserDao(db);
        try (Connection conn = db.getConnection(); Statement st = conn.createStatement()) {
            st.executeUpdate("DELETE FROM messages");
            st.executeUpdate("DELETE FROM users");
            st.executeUpdate("DELETE FROM rooms WHERE name <> 'general'");
        }
    }
    @Test
    void registerAndFindAndLogin() throws SQLException, UsernameTakenException {
        User created = userDao.register("luka", "1234");
        assertTrue(created.getId() > 0);
        assertEquals("luka", created.getUsername());

        assertThrows(UsernameTakenException.class, () -> userDao.register("luka", "5678"));
        assertNull(userDao.findByUsername("unknown_user"));
        assertNotNull(userDao.checkLogin("luka", "1234"));
        assertNull(userDao.checkLogin("luka", "wrong"));
    }
}