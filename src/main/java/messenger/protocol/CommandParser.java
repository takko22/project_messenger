package messenger.protocol;

import java.util.Arrays;

public class CommandParser {
    public record ParsedCommand(String name, String[] args, String rawLine) {
        public String arg(int index) {
            return index >= 0 && index < args.length ? args[index] : null;
        }

        public String restFrom(int index) {
            if (index < 0 || index >= args.length) {
                return "";
            }
            return String.join(" ", Arrays.copyOfRange(args, index, args.length));
        }
    }

    public ParsedCommand parse(String line) {
        if (line == null) {
            return new ParsedCommand("", new String[0], "");
        }
        String trimmed = line.trim();
        if (trimmed.isEmpty()) {
            return new ParsedCommand("", new String[0], line);
        }

        String[] parts = trimmed.split("\\s+");
        String commandName = parts[0].toUpperCase();
        String[] args = Arrays.copyOfRange(parts, 1, parts.length);
        return new ParsedCommand(commandName, args, line);
    }
}