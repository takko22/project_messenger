package server;
import messenger.dao.MessageDao;
import messenger.dao.UserDao;
import messenger.db.Database;
import messenger.exception.UsernameTakenException;
import messenger.server.ChatServer;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

import static org.junit.jupiter.api.Assertions.*;

class ManyClientsTest {
    private static final int PORT = 5555;
    private Database testDb;
    private UserDao userDao;
    private MessageDao messageDao;

    private static String resolveDbPassword() {
        String env = System.getenv("DB_PASSWORD");
        return (env != null && !env.isEmpty()) ? env : "Dadiani34!";
    }

    @BeforeEach
    void setUp() throws SQLException {
        testDb = new Database("jdbc:mysql://localhost:3306/messenger_test", "root", resolveDbPassword());
        userDao = new UserDao(testDb);
        messageDao = new MessageDao(testDb);
        try (Connection conn = testDb.getConnection(); Statement st = conn.createStatement()) {
            st.executeUpdate("DELETE FROM messages");
            st.executeUpdate("DELETE FROM users");
            st.executeUpdate("DELETE FROM rooms WHERE name <> 'general'");
        }
    }

    @Test
    void tenClientsEachSend100MessagesConcurrently() throws Exception {
        Thread serverThread = new Thread(() -> {
            try {
                new ChatServer(PORT, testDb).start();
            } catch (IOException ignored) {
            }
        });
        serverThread.setDaemon(true);
        serverThread.start();
        Thread.sleep(400);

        int clientCount = 10;
        int messagesPerClient = 100;

        for (int i = 0; i < clientCount; i++) {
            try {
                userDao.register("user" + i, "pass123");
            } catch (UsernameTakenException ignored) {
            }
        }

        List<Socket> sockets = new ArrayList<>();
        List<BufferedReader> readers = new ArrayList<>();
        List<PrintWriter> writers = new ArrayList<>();

        try {
            for (int i = 0; i < clientCount; i++) {
                Socket s = new Socket("localhost", PORT);
                BufferedReader in = new BufferedReader(new InputStreamReader(s.getInputStream()));
                PrintWriter out = new PrintWriter(s.getOutputStream(), true);
                out.println("LOGIN user" + i + " pass123");
                String welcome = in.readLine();
                assertNotNull(welcome);
                assertTrue(welcome.startsWith("OK Welcome user" + i + "!"), "Unexpected login line: " + welcome);
                sockets.add(s);
                readers.add(in);
                writers.add(out);
            }

            Thread.sleep(300);

            AtomicInteger[] msgCounts = new AtomicInteger[clientCount];
            for (int i = 0; i < clientCount; i++) {
                msgCounts[i] = new AtomicInteger(0);
            }

            CountDownLatch doneReading = new CountDownLatch(clientCount);
            for (int i = 0; i < clientCount; i++) {
                final int idx = i;
                new Thread(() -> {
                    try {
                        BufferedReader br = readers.get(idx);
                        String line;
                        while (msgCounts[idx].get() < messagesPerClient * clientCount && (line = br.readLine()) != null) {
                            if (line.startsWith("MSG ")) {
                                msgCounts[idx].incrementAndGet();
                            }
                        }
                    } catch (IOException ignored) {
                    } finally {
                        doneReading.countDown();
                    }
                }).start();
            }

            for (int i = 0; i < clientCount; i++) {
                final int idx = i;
                new Thread(() -> {
                    PrintWriter pw = writers.get(idx);
                    for (int m = 0; m < messagesPerClient; m++) {
                        pw.println("MSG hello from user" + idx + " #" + m);
                    }
                }).start();
            }

            assertTrue(doneReading.await(30, TimeUnit.SECONDS), "Timed out waiting for MSG lines");
            assertEquals(1000, messageDao.count());
            for (int i = 0; i < clientCount; i++) {
                assertEquals(1000, msgCounts[i].get(), "Client " + i + " did not receive 1000 MSG lines");
            }
        } finally {
            for (PrintWriter pw : writers) {
                try {
                    pw.println("QUIT");
                } catch (Exception ignored) {
                }
            }
            for (Socket s : sockets) {
                try {
                    s.close();
                } catch (IOException ignored) {
                }
            }
            serverThread.interrupt();
        }
    }
}