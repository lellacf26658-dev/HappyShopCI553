package ci553.happyshop.account;

import ci553.happyshop.storageAccess.AccountRW;

/**
 * The rules for signing in and creating accounts. It knows nothing about the screen.
 * SKELETON for the Red stage of TDD.
 */
public class AccountService {
    public static final int MIN_USERNAME_LENGTH = 3;
    public static final int MAX_USERNAME_LENGTH = 20;
    public static final int MIN_PASSWORD_LENGTH = 8;
    public static final int MAX_PASSWORD_LENGTH = 64;

    /** Both dependencies are injected, so tests can use an in-memory store and a fast hasher. */
    public AccountService(AccountRW accountRW, PasswordHasher hasher) {
    }

    /**
     * Creates a CUSTOMER account. There is no role parameter, so a caller cannot ask for EMPLOYEE.
     */
    public Account createAccount(String username, String password)
            throws InvalidUsernameException, InvalidPasswordException, UsernameTakenException {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    /** Returns the matching account, or throws if the username or password is wrong. */
    public Account signIn(String username, String password) throws InvalidCredentialsException {
        throw new UnsupportedOperationException("Not implemented yet");
    }
}
