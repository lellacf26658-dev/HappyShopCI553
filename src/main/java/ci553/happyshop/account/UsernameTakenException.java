package ci553.happyshop.account;

/** Thrown when signing up with a username that already exists. */
public class UsernameTakenException extends AccountException {
    public UsernameTakenException(String message) {
        super(message);
    }
}
