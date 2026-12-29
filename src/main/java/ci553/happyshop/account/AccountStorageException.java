package ci553.happyshop.account;

/**
 * Thrown when accounts cannot be read or saved, e.g. the database is unavailable.
 *
 * Unchecked (extends RuntimeException) because the user cannot fix it by typing something
 * different. It must not be hidden, or a broken database would look like a wrong password.
 */
public class AccountStorageException extends RuntimeException {
    public AccountStorageException(String message, Throwable cause) {
        super(message, cause);
    }
}
