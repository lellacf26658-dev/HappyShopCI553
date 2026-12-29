package ci553.happyshop.account;

/** Thrown when signing up with a password that breaks the password rules. */
public class InvalidPasswordException extends AccountException {
    public InvalidPasswordException(String message) {
        super(message);
    }
}
