package ci553.happyshop.account;

import ci553.happyshop.storageAccess.AccountRW;

import java.util.Locale;

/**
 * The rules for signing in and creating accounts. It knows nothing about the screen.
 */
public class AccountService {
    public static final int MIN_USERNAME_LENGTH = 3;
    public static final int MAX_USERNAME_LENGTH = 20;
    public static final int MIN_PASSWORD_LENGTH = 8;
    public static final int MAX_PASSWORD_LENGTH = 64;

    private final AccountRW accountRW;
    private final PasswordHasher hasher;

    /** Both dependencies are injected, so tests can use an in-memory store and a fast hasher. */
    public AccountService(AccountRW accountRW, PasswordHasher hasher) {
        this.accountRW = accountRW;
        this.hasher = hasher;
    }

    /**
     * Creates a CUSTOMER account. There is no role parameter, so a caller cannot ask for EMPLOYEE.
     */
    public Account createAccount(String username, String password)
            throws InvalidUsernameException, InvalidPasswordException, UsernameTakenException {
        if (username == null || username.isBlank()) {
            throw new InvalidUsernameException("Please enter a username.");
        }
        String name = username.trim().toLowerCase(Locale.ROOT); // "Anna" and "anna" are the same user
        if (name.length() < 3 || name.length() > 20 || !name.matches("[a-z0-9_]+")) {
            throw new InvalidUsernameException("Username must be 3 to 20 letters, numbers or underscores.");
        }
        if (password == null || password.isBlank()) {
            throw new InvalidPasswordException("Please enter a password.");
        }
        if (password.length() < 8 || password.length() > 64) {
            throw new InvalidPasswordException("Password must be 8 to 64 characters long.");
        }
        String salt = hasher.generateSalt();
        Account account = new Account(name, hasher.hash(password, salt), salt, Role.CUSTOMER);
        // insertAccount() refuses duplicates itself, so two windows cannot both take the same username
        if (!accountRW.insertAccount(account)) {
            throw new UsernameTakenException("That username is already taken.");
        }
        return account;
    }

    /** Returns the matching account, or throws if the username or password is wrong. */
    public Account signIn(String username, String password) throws InvalidCredentialsException {
        if (username == null || password == null) {
            throw new InvalidCredentialsException("Wrong username or password.");
        }
        Account account = accountRW.findByUsername(username.trim().toLowerCase(Locale.ROOT));
        if (account == null || !hasher.matches(password, account.getSalt(), account.getPasswordHash())) {
            throw new InvalidCredentialsException("Wrong username or password.");
        }
        return account;
    }
}
