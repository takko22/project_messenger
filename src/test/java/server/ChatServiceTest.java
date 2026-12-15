package server;
import messenger.server.ChatService;
import messenger.server.Recipient;
import org.junit.jupiter.api.Test;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class ChatServiceTest {

    private static class FakeRecipient implements Recipient {
        private final String username;
        private String room;
        private final List<String> received = new ArrayList<>();

        FakeRecipient(String username, String room) {
            this.username = username;
            this.room = room;
        }

        @Override
        public String getUsername() {
            return username;
        }

        @Override
        public String getCurrentRoom() {
            return room;
        }

        @Override
        public void send(String line) {
            received.add(line);
        }
    }

    @Test
    void addDuplicateReturnsFalse() {
        ChatService service = new ChatService();
        FakeRecipient r1 = new FakeRecipient("luka", "general");
        FakeRecipient r2 = new FakeRecipient("luka", "games");

        assertTrue(service.addOnline(r1));
        assertFalse(service.addOnline(r2));
    }

    @Test
    void broadcastSkipsExceptUsernameAndOtherRooms() {
        ChatService service = new ChatService();
        FakeRecipient luka = new FakeRecipient("luka", "general");
        FakeRecipient nino = new FakeRecipient("nino", "general");
        FakeRecipient gio = new FakeRecipient("gio", "games");

        service.addOnline(luka);
        service.addOnline(nino);
        service.addOnline(gio);

        service.broadcastToRoom("general", "MSG hi", "luka");

        assertTrue(luka.received.isEmpty());
        assertEquals(List.of("MSG hi"), nino.received);
        assertTrue(gio.received.isEmpty());
    }

    @Test
    void sendPrivateOfflineReturnsFalse() {
        ChatService service = new ChatService();
        assertFalse(service.sendPrivate("nino", "PRIVATE test"));
    }

    @Test
    void onlineUsersIsSortedAndDefensiveCopy() {
        ChatService service = new ChatService();
        service.addOnline(new FakeRecipient("nino", "games"));
        service.addOnline(new FakeRecipient("gio", "general"));
        service.addOnline(new FakeRecipient("luka", "general"));

        List<String> users = service.onlineUsers();
        assertEquals(List.of("gio (general)", "luka (general)", "nino (games)"), users);

        users.clear();
        assertEquals(3, service.onlineUsers().size());
    }
}