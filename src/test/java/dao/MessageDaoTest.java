package dao;
import messenger.dao.MessageDao;
import messenger.dao.RoomDao;
import messenger.dao.UserDao;
import messenger.db.Database;
import messenger.exception.UsernameTakenException;
import messenger.model.Message;
import messenger.model.Room;
import messenger.model.User;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class MessageDaoTest {
    private Database db;
    private UserDao userDao;
    private RoomDao roomDao;
    private MessageDao messageDao;

    private static String resolveDbPassword() {
        String env = System.getenv("DB_PASSWORD");
        return (env != null && !env.isEmpty()) ? env : "Dadiani34!";
    }

    @BeforeEach
    void setUp() throws SQLException, UsernameTakenException {
        db = new Database("jdbc:mysql://localhost:3306/messenger_test", "root", resolveDbPassword());
        userDao = new UserDao(db);
        roomDao = new RoomDao(db);
        messageDao = new MessageDao(db);

        try (Connection conn = db.getConnection(); Statement st = conn.createStatement()) {
            st.executeUpdate("DELETE FROM messages");
            st.executeUpdate("DELETE FROM users");
            st.executeUpdate("DELETE FROM rooms WHERE name <> 'general'");
        }
    }

    @Test
    void savesMessagesAndReturnsLast20OldestFirst() throws SQLException, UsernameTakenException {
        User sender = userDao.register("luka", "1234");
        User receiver = userDao.register("nino", "1234");
        Room general = roomDao.findOrCreate("general");
        Room other = roomDao.findOrCreate("games");

        for (int i = 1; i <= 25; i++) {
            messageDao.saveRoomMessage(sender.getId(), general.getId(), "msg " + i);
        }
        messageDao.saveRoomMessage(sender.getId(), other.getId(), "other room msg");
        messageDao.savePrivateMessage(sender.getId(), receiver.getId(), "private msg");

        List<Message> last20 = messageDao.findLastInRoom(general.getId(), 20);
        assertEquals(20, last20.size());
        assertEquals("msg 6", last20.get(0).getText());
        assertEquals("msg 25", last20.get(19).getText());
        assertEquals("luka", last20.get(0).getSenderName());
        assertNotNull(last20.get(0).getSentAt());
        assertEquals(27, messageDao.count());
    }
}