package messenger.server;
import messenger.dao.MessageDao;
import messenger.dao.RoomDao;
import messenger.dao.UserDao;
import messenger.exception.InvalidCommandException;
import messenger.exception.UsernameTakenException;
import messenger.model.Message;
import messenger.model.Room;
import messenger.model.User;
import messenger.protocol.Command;
import messenger.protocol.CommandParser;
import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.sql.SQLException;
import java.util.List;
public class ClientHandler implements Runnable, Recipient {
    private final Socket socket;
    private final BufferedReader in;
    private final PrintWriter out;
    private final ChatService chat;
    private final UserDao users;
    private final RoomDao rooms;
    private final MessageDao messages;
    private User user;
    private Room currentRoom;

    public ClientHandler(Socket socket, ChatService chat, UserDao users, RoomDao rooms, MessageDao messages) throws IOException {
        this.socket = socket;
        this.chat = chat;
        this.users = users;
        this.rooms = rooms;
        this.messages = messages;
        this.in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
        this.out = new PrintWriter(socket.getOutputStream(), true);
    }
    @Override
    public void run() {
        CommandParser parser = new CommandParser();
        try {
            String line;
            while ((line = in.readLine()) != null) {
                if (line.trim().isEmpty()) {
                    continue;
                }
                try {
                    Command cmd = parser.parse(line);
                    String name = cmd.getName();

                    if (user == null && !name.equals("REGISTER") && !name.equals("LOGIN") && !name.equals("QUIT")) {
                        send("ERROR Please log in first");
                        continue;
                    }

                    switch (name) {
                        case "REGISTER":
                            handleRegister(cmd);
                            break;
                        case "LOGIN":
                            handleLogin(cmd);
                            break;
                        case "MSG":
                            handleMsg(cmd);
                            break;
                        case "HISTORY":
                            handleHistory(cmd);
                            break;
                        case "USERS":
                            handleUsers(cmd);
                            break;
                        case "JOIN":
                            handleJoin(cmd);
                            break;
                        case "ROOMS":
                            handleRooms(cmd);
                            break;
                        case "W":
                            handleWhisper(cmd);
                            break;
                        case "QUIT":
                            handleQuit(cmd);
                            return;
                    }
                } catch (InvalidCommandException e) {
                    send("ERROR " + e.getMessage());
                } catch (SQLException e) {
                    send("ERROR Database error");
                }
            }
        } catch (IOException ignored) {
        } finally {
            logout();
            try {
                socket.close();
            } catch (IOException ignored) {
            }
        }
    }
    @Override
    public void send(String line) {
        out.println(line);
    }

    @Override
    public String getUsername() {
        return user != null ? user.getUsername() : null;
    }

    @Override
    public String getCurrentRoom() {
        return currentRoom != null ? currentRoom.getName() : null;
    }
    private void handleRegister(Command c) throws SQLException {
        if (user != null) {
            send("ERROR You are already logged in");
            return;
        }
        String username = c.getArg(0);
        String password = c.getArg(1);

        if (!username.matches("[a-zA-Z0-9_]{3,30}")) {
            send("ERROR Username must be 3-30 letters, digits or _");
            return;
        }
        if (password.length() < 4) {
            send("ERROR Password must be at least 4 characters");
            return;
        }
        try {
            users.register(username, password);
            send("OK Registered. Please log in.");
        } catch (UsernameTakenException e) {
            send("ERROR " + e.getMessage());
        }
    }
    private void handleLogin(Command c) throws SQLException {
        if (user != null) {
            send("ERROR You are already logged in");
            return;
        }
        String username = c.getArg(0);
        String password = c.getArg(1);

        User found = users.checkLogin(username, password);
        if (found == null) {
            send("ERROR Wrong username or password");
            return;
        }
        Room generalRoom = rooms.findOrCreate("general");
        synchronized (chat) {
            if (chat.isOnline(found.getUsername())) {
                send("ERROR " + found.getUsername() + " is already logged in");
                return;
            }
            this.user = found;
            this.currentRoom = generalRoom;
            chat.addOnline(this);
        }
        int countHere = chat.countInRoom("general");
        send("OK Welcome " + user.getUsername() + "! You are in general. " + countHere + " online here.");

        List<Message> history = messages.findLastInRoom(generalRoom.getId(), 20);
        for (Message m : history) {
            send("MSG " + m.format());
        }

        chat.broadcastToRoom("general", "INFO " + user.getUsername() + " joined general", user.getUsername());
    }
    private void handleMsg(Command c) throws SQLException {
        String text = c.getArg(0);
        if (text.length() > 500) {
            send("ERROR Message is too long (max 500)");
            return;
        }
        Message saved = messages.saveRoomMessage(user.getId(), currentRoom.getId(), text);
        chat.broadcastToRoom(currentRoom.getName(), "MSG " + saved.format(), null);
    }

    private void handleHistory(Command c) throws SQLException {
        List<Message> history = messages.findLastInRoom(currentRoom.getId(), 20);
        if (history.isEmpty()) {
            send("INFO No messages yet");
            return;
        }
        for (Message m : history) {
            send("MSG " + m.format());
        }
    }
    private void handleUsers(Command c) {
        List<String> online = chat.onlineUsers();
        send("OK Online: " + String.join(", ", online));
    }

    private void handleJoin(Command c) throws SQLException {
        String requested = c.getArg(0).toLowerCase();
        if (!requested.matches("[a-z0-9-]{2,30}")) {
            send("ERROR Room name must be 2-30 letters, digits or -");
            return;
        }
        if (requested.equals(currentRoom.getName())) {
            send("ERROR You are already in " + requested);
            return;
        }
        Room targetRoom = rooms.findOrCreate(requested);
        String oldRoomName = currentRoom.getName();

        synchronized (chat) {
            this.currentRoom = targetRoom;
        }

        chat.broadcastToRoom(oldRoomName, "INFO " + user.getUsername() + " left " + oldRoomName, user.getUsername());
        send("OK You are now in " + targetRoom.getName());

        List<Message> history = messages.findLastInRoom(targetRoom.getId(), 20);
        for (Message m : history) {
            send("MSG " + m.format());
        }

        chat.broadcastToRoom(targetRoom.getName(), "INFO " + user.getUsername() + " joined " + targetRoom.getName(), user.getUsername());
    }
    private void handleRooms(Command c) throws SQLException {
        List<Room> allRooms = rooms.findAll();
        List<String> names = allRooms.stream().map(Room::getName).toList();
        send("OK Rooms: " + String.join(", ", names));
    }

    private void handleWhisper(Command c) throws SQLException {
        String targetUsername = c.getArg(0);
        String text = c.getArg(1);

        if (user.getUsername().equals(targetUsername)) {
            send("ERROR You cannot message yourself");
            return;
        }
        if (text.length() > 500) {
            send("ERROR Message is too long (max 500)");
            return;
        }

        User targetUser = users.findByUsername(targetUsername);
        if (targetUser == null) {
            send("ERROR User " + targetUsername + " not found");
            return;
        }
        if (!chat.isOnline(targetUsername)) {
            send("ERROR " + targetUsername + " is not online");
            return;
        }

        Message saved = messages.savePrivateMessage(user.getId(), targetUser.getId(), text);
        chat.sendPrivate(targetUsername, "PRIVATE " + saved.format());
        send("OK Sent to " + targetUsername);
    }

    private void handleQuit(Command c) {
        send("OK Bye!");
    }
    private void logout() {
        if (user != null) {
            String username = user.getUsername();
            String roomName = currentRoom != null ? currentRoom.getName() : null;
            chat.removeOnline(username);
            user = null;
            currentRoom = null;
            if (roomName != null) {
                chat.broadcastToRoom(roomName, "INFO " + username + " left " + roomName, username);
            }
        }
    }
}