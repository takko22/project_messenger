package messenger.server;

import messenger.dao.MessageDao;
import messenger.dao.RoomDao;
import messenger.dao.UserDao;
import messenger.db.Database;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;

public class ChatServer {
    private final int port;
    private final Database db;

    public ChatServer(int port, Database db) {
        this.port = port;
        this.db = db;
    }

    public void start() throws IOException {
        UserDao users = new UserDao(db);
        RoomDao rooms = new RoomDao(db);
        MessageDao messages = new MessageDao(db);
        ChatService chat = new ChatService();

        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println("Server started on port " + port);
            while (true) {
                Socket clientSocket = serverSocket.accept();
                new Thread(new ClientHandler(clientSocket, chat, users, rooms, messages)).start();
            }
        }
    }

    public static void main(String[] args) throws IOException {
        String dbPassword = System.getenv("DB_PASSWORD");
        if (dbPassword == null || dbPassword.isEmpty()) {
            dbPassword = "Dadiani34!";
        }
        Database db = new Database("jdbc:mysql://localhost:3306/messenger", "root", dbPassword);
        new ChatServer(5000, db).start();
    }
}