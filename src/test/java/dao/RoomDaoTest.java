package dao;
import messenger.dao.RoomDao;
import messenger.db.Database;
import messenger.model.Room;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;
import static org.junit.jupiter.api.Assertions.*;

class RoomDaoTest {
    private Database db;
    private RoomDao roomDao;

    @BeforeEach
    void setUp() throws SQLException {
        db = new Database("jdbc:mysql://localhost:3306/messenger_test", "root", "");
        roomDao = new RoomDao(db);
        try (Connection conn = db.getConnection(); Statement st = conn.createStatement()) {
            st.executeUpdate("DELETE FROM messages");
            st.executeUpdate("DELETE FROM users");
            st.executeUpdate("DELETE FROM rooms WHERE name <> 'general'");
        }
    }
    @Test
    void generalExistsFindOrCreateAndSortedFindAll() throws SQLException {
        assertNotNull(roomDao.findByName("general"));

        Room r1 = roomDao.findOrCreate("games");
        Room r2 = roomDao.findOrCreate("games");
        assertEquals(r1.getId(), r2.getId());

        roomDao.findOrCreate("homework");
        List<Room> all = roomDao.findAll();
        assertEquals(List.of("games", "general", "homework"), all.stream().map(Room::getName).toList());
    }
}