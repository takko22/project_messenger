package messenger.server;

import messenger.db.DatabaseConfig;
import messenger.protocol.CommandParser;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ChatServer {
    private final int port;
    private final CommandParser parser = new CommandParser();
    private final Map<String, ClientHandler> onlineUsers = new ConcurrentHashMap<>();

    public ChatServer(int port) {
        this.port = port;
    }

    public void start() {
        System.out.println("Starting messenger server on port " + port + "...");
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            while (true) {
                Socket clientSocket = serverSocket.accept();
                ClientHandler handler = new ClientHandler(clientSocket, this, parser);
                Thread thread = new Thread(handler);
                thread.setDaemon(true);
                thread.start();
            }
        } catch (IOException e) {
            System.err.println("Server error: " + e.getMessage());
        }
    }

    public boolean registerOnlineUser(String username, ClientHandler handler) {
        return onlineUsers.putIfAbsent(username, handler) == null;
    }

    public void removeOnlineUser(String username) {
        if (username != null) {
            onlineUsers.remove(username);
        }
    }

    public ClientHandler getOnlineUser(String username) {
        return onlineUsers.get(username);
    }

    public Iterable<ClientHandler> getAllOnlineUsers() {
        return onlineUsers.values();
    }

    public static void main(String[] args) {
        int port = 5555;
        if (args.length > 0) {
            port = Integer.parseInt(args[0]);
        }
        DatabaseConfig.ensureInitialized();
        new ChatServer(port).start();
    }
}