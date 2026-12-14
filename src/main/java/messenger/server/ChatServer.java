package messenger.server;

import messenger.db.Database;
import messenger.dao.MessageDao;
import messenger.dao.RoomDao;
import messenger.dao.UserDao;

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
        UserDao userDao = new UserDao(db);
        RoomDao roomDao = new RoomDao(db);
        MessageDao messageDao = new MessageDao(db);
        ChatService chatService = new ChatService();

        try (ServerSocket serverSocket = new ServerSocket(port)) {
            System.out.println("Server started on port " + port);
            while (true) {
                Socket clientSocket = serverSocket.accept();
                ClientHandler handler = new ClientHandler(clientSocket, chatService, userDao, roomDao, messageDao);
                new Thread(handler).start();
            }
        }
    }

    public static void main(String[] args) throws IOException {
        Database db = new Database("jdbc:mysql://localhost:3306/messenger", "root", "");
        new ChatServer(5000, db).start();
    }
}