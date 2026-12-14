package messenger.server;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
public class ChatService {
    private final Map<String, Recipient> online = new HashMap<>();
    public synchronized boolean addOnline(Recipient r) {
        String username = r.getUsername();
        if (username == null || online.containsKey(username)) {
            return false;
        }
        online.put(username, r);
        return true;
    }
    public synchronized void removeOnline(String username) {
        if (username != null) {
            online.remove(username);
        }
    }

    public synchronized boolean isOnline(String username) {
        return username != null && online.containsKey(username);
    }
    public synchronized void broadcastToRoom(String room, String line, String exceptUsername) {
        for (Recipient r : online.values()) {
            if (room != null && room.equals(r.getCurrentRoom())) {
                if (exceptUsername == null || !exceptUsername.equals(r.getUsername())) {
                    r.send(line);
                }
            }
        }
    }
    public synchronized boolean sendprivate(String toUsername, String line) {
        Recipient target = online.get(toUsername);
        if (target == null) {
            return false;
        }
        target.send(line);
        return true;
    }

    public synchronized int countInoom(String room) {
        int count = 0;
        for (Recipient r : online.values()) {
            if (room != null && room.equals(r.getCurrentRoom())) {
                count++;
            }
        }
        return count;
    }
    public synchronized List<String> onlineUsers() {
        List<String> list = new ArrayList<>();
        for (Recipient r : online.values()) {
            list.add(r.getUsername() + " (" + r.getCurrentRoom() + ")");
        }
        Collections.sort(list);
        return list;
    }
}