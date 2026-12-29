package ci553.happyshop.account;

/** Thrown when signing in fails. The message never says whether the username or the password was wrong. */
public class InvalidCredentialsException extends AccountException {
    public InvalidCredentialsException(String message) {
        super(message);
    }
}
