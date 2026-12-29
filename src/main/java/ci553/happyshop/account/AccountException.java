package ci553.happyshop.account;

/**
 * Parent of the account problems a user can fix by typing something different.
 *
 * Checked (extends Exception) because these are expected in normal use: the compiler
 * makes every caller handle them, so the user always gets a message.
 */
public abstract class AccountException extends Exception {
    protected AccountException(String message) {
        super(message);
    }
}
