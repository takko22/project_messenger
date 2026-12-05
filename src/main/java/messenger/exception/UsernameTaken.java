package messenger.exception;

public class UsernameTaken extends Exception {
    public UsernameTaken(String username) {
        super("Username " + username + " is taken");
    }
}