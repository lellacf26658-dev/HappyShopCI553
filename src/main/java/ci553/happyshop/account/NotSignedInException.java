package ci553.happyshop.account;

/** Thrown when a guest tries to use something that needs an account, such as the wishlist. */
public class NotSignedInException extends AccountException {
    public NotSignedInException(String message) {
        super(message);
    }
}
