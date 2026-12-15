package dao;
import messenger.db.Database;
import messenger.dao.RoomDao;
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

    private static String resolveDbPassword() {
        String env = System.getenv("DB_PASSWORD");
        return (env != null && !env.isEmpty()) ? env : "Dadiani34!";
    }

    @BeforeEach
    void setUp() throws SQLException {
        db = new Database("jdbc:mysql://localhost:3306/messenger_test", "root", resolveDbPassword());
        roomDao = new RoomDao(db);

        try (Connection conn = db.getConnection(); Statement st = conn.createStatement()) {
            st.executeUpdate("DELETE FROM messages");
            st.executeUpdate("DELETE FROM users");
            st.executeUpdate("DELETE FROM rooms WHERE name <> 'general'");
        }
    }

    @Test
    void generalExistsFindOrCreateIsIdempotentAndFindAllIsSorted() throws SQLException {
        assertNotNull(roomDao.findByName("general"));

        Room first = roomDao.findOrCreate("games");
        Room second = roomDao.findOrCreate("games");
        assertEquals(first.getId(), second.getId());

        roomDao.findOrCreate("homework");
        List<Room> all = roomDao.findAll();
        List<String> names = all.stream().map(Room::getName).toList();
        assertEquals(List.of("games", "general", "homework"), names);
    }
}