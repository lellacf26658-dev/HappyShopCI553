package ci553.happyshop.account;

/** Thrown when signing up with a username that breaks the username rules. */
public class InvalidUsernameException extends AccountException {
    public InvalidUsernameException(String message) {
        super(message);
    }
}
