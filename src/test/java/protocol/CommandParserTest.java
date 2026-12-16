package protocol;
import messenger.exception.InvalidCommandException;
import messenger.protocol.CommandParser;
import messenger.protocol.Command;
import org.junit.jupiter.api.Test;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CommandParserTest {
    private final CommandParser parser = new CommandParser();

    @Test
    void parsesAllCommandsCaseInsensitive() throws InvalidCommandException {
        Command reg = parser.parse("register luka 1234");
        assertEquals("REGISTER", reg.getName());
        assertEquals(List.of("luka", "1234"), reg.getArgs());

        Command login = parser.parse("LoGiN luka 1234");
        assertEquals("LOGIN", login.getName());
        assertEquals(List.of("luka", "1234"), login.getArgs());

        Command msg = parser.parse("msg hello everyone here");
        assertEquals("MSG", msg.getName());
        assertEquals(List.of("hello everyone here"), msg.getArgs());

        assertEquals("HISTORY", parser.parse("history").getName());
        assertEquals("USERS", parser.parse("users").getName());
        assertEquals("QUIT", parser.parse("quit").getName());
        assertEquals("ROOMS", parser.parse("rooms").getName());

        Command join = parser.parse("join games");
        assertEquals("JOIN", join.getName());
        assertEquals(List.of("games"), join.getArgs());

        Command whisper = parser.parse("w nino come to games now");
        assertEquals("W", whisper.getName());
        assertEquals(List.of("nino", "come to games now"), whisper.getArgs());
    }

    @Test
    void throwsOnInvalidInput() {
        assertThrows(InvalidCommandException.class, () -> parser.parse(""));
        assertThrows(InvalidCommandException.class, () -> parser.parse("   "));
        assertThrows(InvalidCommandException.class, () -> parser.parse("HELLO"));
        assertThrows(InvalidCommandException.class, () -> parser.parse("LOGIN luka"));
        assertThrows(InvalidCommandException.class, () -> parser.parse("LOGIN luka 1234 extra"));
        assertThrows(InvalidCommandException.class, () -> parser.parse("JOIN"));
        assertThrows(InvalidCommandException.class, () -> parser.parse("JOIN games extra"));
        assertThrows(InvalidCommandException.class, () -> parser.parse("W nino"));
        assertThrows(InvalidCommandException.class, () -> parser.parse("MSG"));
    }
}