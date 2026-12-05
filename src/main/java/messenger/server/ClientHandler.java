package messenger.server;
import messenger.dao.MessageDao;
import messenger.dao.RoomDao;
import messenger.dao.UserDao;
import messenger.db.DatabaseConfig;
import messenger.model.User;
import messenger.protocol.CommandParser;
import messenger.protocol.CommandParser.ParsedCommand;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Optional;

public class ClientHandler implements Runnable {
    private final Socket socket;
    private final ChatServer server;
    private final CommandParser parser;
    private PrintWriter out;
    private Optional<User> currentUser;
    private Integer currentRoomId;

    public ClientHandler(Socket socket, ChatServer server, CommandParser parser) {
        this.socket = socket;
        this.server = server;
        this.parser = parser;
    }

    @Override
    public void run() {
        try (
                Connection conn = DatabaseConfig.getConnection();
                BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
                PrintWriter writer = new PrintWriter(socket.getOutputStream(), true)
        ) {
            this.out = writer;
            UserDao userDao = new UserDao(conn);
            RoomDao roomDao = new RoomDao(conn);
            MessageDao messageDao = new MessageDao(conn);

            out.println("OK Connected");

            String line;
            while ((line = in.readLine()) != null) {
                ParsedCommand cmd = parser.parse(line);
                if (cmd.name().equals("LOGIN")) {
                    String username = cmd.arg(0);
                    currentUser = userDao.findByUsername(username);
                    server.registerOnlineUser(currentUser.getUsername(), this);
                    out.println("OK Logged in");
                } else if (cmd.name().equals("MSG")) {
                    String text = cmd.restFrom(0);
                    messageDao.saveMessage(currentRoomId, currentUser.getId(), currentUser.getUsername(), text);
                    broadcastToRoom(currentRoomId, currentUser.getUsername() + ": " + text);
                }
            }
        } catch (IOException | SQLException e) {
            System.err.println("Client error: " + e.getMessage());
        } finally {
            try {
                socket.close();
            } catch (IOException ignored) {
            }
        }
    }

    private void broadcastToRoom(int roomId, String line) {
        for (ClientHandler handler : server.getAllOnlineUsers()) {
            if (handler.currentUser != null && Integer.valueOf(roomId).equals(handler.currentRoomId)) {
                handler.out.println(line);
            }
        }
    }
}