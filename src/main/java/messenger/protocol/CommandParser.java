package messenger.protocol;

import messenger.exception.InvalidCommandException;
import messenger.server.Command;
import java.util.ArrayList;
import java.util.List;
public class CommandParser {
    public Command parse(String line) throws InvalidCommandException {
        if (line == null || line.trim().isEmpty()) {
            throw new InvalidCommandException("Empty command");
        }

        String trimmed = line.trim();
        int firstSpace = trimmed.indexOf(' ');
        String name = (firstSpace == -1 ? trimmed : trimmed.substring(0, firstSpace)).toUpperCase();
        String rest = firstSpace == -1 ? "" : trimmed.substring(firstSpace + 1).trim();

        switch (name) {
            case "REGISTER": {
                String[] parts = rest.isEmpty() ? new String[0] : rest.split("\\s+");
                if (parts.length != 2) {
                    throw new InvalidCommandException("Usage: REGISTER <username> <password>");
                }
                return new Command(name, List.of(parts[0], parts[1]));
            } case "LOGIN": {
                String[] parts = rest.isEmpty() ? new String[0] : rest.split("\\s+");
                if (parts.length != 2) {
                    throw new InvalidCommandException("Usage: LOGIN <username> <password>");
                }return new Command(name, List.of(parts[0], parts[1]));
            }
            case "MSG": {
                if (rest.isEmpty()) {
                    throw new InvalidCommandException("Usage: MSG <text>");
                }
                List<String> args = new ArrayList<>();
                args.add(rest);
                return new Command(name, args);
            }
            case "HISTORY": {
                if (!rest.isEmpty()) {
                    throw new InvalidCommandException("Usage: HISTORY");
                }
                return new Command(name, List.of());
            }
            case "USERS": {
                if (!rest.isEmpty()) {
                    throw new InvalidCommandException("Usage: USERS");
                }return new Command(name, List.of());
            }
            case "QUIT": {
                if (!rest.isEmpty()) {
                    throw new InvalidCommandException("Usage: QUIT");
                }
                return new Command(name, List.of());
            }
            case "JOIN": {
                String[] parts = rest.isEmpty() ? new String[0] : rest.split("\\s+");
                if (parts.length != 1) {
                    throw new InvalidCommandException("Usage: JOIN <room>");
                }
                return new Command(name, List.of(parts[0]));
            }
            case "ROOMS": {
                if (!rest.isEmpty()) {
                    throw new InvalidCommandException("Usage: ROOMS");
                }return new Command(name, List.of());
            }
            case "W": {
                if (rest.isEmpty()) {
                    throw new InvalidCommandException("Usage: W <username> <text>");
                }
                int spaceIdx = rest.indexOf(' ');
                if (spaceIdx == -1) {throw new InvalidCommandException("Usage: W <username> <text>");
                }
                String targetUser = rest.substring(0, spaceIdx);
                String messageText = rest.substring(spaceIdx + 1).trim();
                if (messageText.isEmpty()) {
                    throw new InvalidCommandException("Usage: W <username> <text>");
                }
                return new Command(name, List.of(targetUser, messageText));
            }
            default:
                throw new InvalidCommandException("Unknown command: " + name);
        }
    }
}