# Messenger
A multi-client console chat application built with Java sockets, multithreading, JDBC with MySQL, and JUnit 5. It consists of a central `ChatServer` (listening on port `5000` by default) and multiple `ChatClient` console instances where users can register, log in, send room messages, switch or create rooms, view online users and room history, and send private messages.
## Setup & How to Run
1. **Create the databases (`messenger` and `messenger_test`):**
   run `sql/schema.sql` in MySQL Workbench (or via the MySQL CLI)
2. **Start the server:**
   run `messenger.server.ChatServer` once. it starts on port `5000` and prints:
   `Server started on port 5000`
3. **Allow multiple client instances in IntelliJ IDEA:**
   ppen **Run/Debug Configurations** -> select `ChatClient` -> **Modify options** -> check **Allow multiple instances** -> click **OK**
4. **Start clients:**
   run `messenger.client.ChatClient` multiple times in the **Run** tool window (one tab per user). Each connects to `localhost:5000`
5. **Run tests:**
   run the unit and integration tests under `src/test/java/messenger` (including `CommandParserTest`, `ChatServiceTest`, `UserDaoTest`, `RoomDaoTest`, `MessageDaoTest`, and `ManyClientsTest`)

## Commands
Command names are case-insensitive (for example, `login` or `LOGIN`).

| Command | When | Description |
| :--- | :--- | :--- |
| `REGISTER <username> <password>` | Before login | Creates a new account (username: 3–30 letters, digits, or `_`; password: at least 4 characters) |
| `LOGIN <username> <password>` | Before login | Logs into an account and places the user in `general` with the last 20 room messages |
| `MSG <text>` | After login | Sends a message (up to 500 characters) to everyone in your current room and saves it |
| `JOIN <room>` | After login | Moves to `<room>` (lowercased; created if it does not exist, 2–30 letters, digits, or `-`) |
| `ROOMS` | After login | Lists all existing rooms alphabetically (`A`–`Z`) |
| `USERS` | After login | Lists all currently online users and their current rooms alphabetically (`A`–`Z`) |
| `HISTORY` | After login | Shows up to the last 20 messages in your current room (oldest first) |
| `W <username> <text>` | After login | Sends a private message to an online user regardless of room and saves it |
| `QUIT` | Any time | Disconnects cleanly from the server |

## Screenshots
- **Chat session 1:** ![Chat Session 1](docs/chat%201.png)
- **Chat session 2:** ![Chat Session 2](docs/chat%202.png)
- **Chat session 3:** ![Chat Session 3](docs/chat%203.png)
- **Multi-client concurrency test:** ![ManyClientsTest](docs/manyClientsTest.png)