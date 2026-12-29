package ci553.happyshop.account;

import ci553.happyshop.storageAccess.AccountRW;

/**
 * Signs users in and creates accounts. It knows nothing about the screen: problems are
 * reported by throwing exceptions, and LoginModel decides how to show them.
 *
 * What makes a username or password acceptable is decided by {@link AccountRules}.
 */
public class AccountService {
    private final AccountRW accountRW;
    private final PasswordHasher hasher;

    /**
     * Both dependencies are injected, so tests can use an in-memory store and a fast hasher.
     *
     * @param accountRW where accounts are saved
     * @param hasher    turns passwords into salted hashes
     */
    public AccountService(AccountRW accountRW, PasswordHasher hasher) {
        this.accountRW = accountRW;
        this.hasher = hasher;
    }

    /**
     * Creates and saves a CUSTOMER account.
     * There is no role parameter, so no caller can ask for an EMPLOYEE.
     *
     * @param username the username as typed
     * @param password the password as typed; only its salted hash is saved
     * @return the saved account
     * @throws InvalidUsernameException if the username breaks a rule
     * @throws InvalidPasswordException if the password breaks a rule
     * @throws UsernameTakenException   if the username already exists
     */
    public Account createAccount(String username, String password)
            throws InvalidUsernameException, InvalidPasswordException, UsernameTakenException {
        String name = username == null ? "" : AccountRules.normaliseUsername(username);
        AccountRules.checkUsername(name);
        AccountRules.checkPassword(password);

        String salt = hasher.generateSalt();
        Account account = new Account(name, hasher.hash(password, salt), salt, Role.CUSTOMER);

        // Saving is what checks for duplicates. Looking first and saving afterwards would leave
        // a gap in which another window could take the same username.
        if (!accountRW.insertAccount(account)) {
            throw new UsernameTakenException("That username is already taken.");
        }
        return account;
    }

    /**
     * Finds the account that matches a username and password.
     *
     * @param username the username as typed
     * @param password the password as typed
     * @return the matching account
     * @throws InvalidCredentialsException if either is wrong or missing
     */
    public Account signIn(String username, String password) throws InvalidCredentialsException {
        if (username == null || password == null) {
            throw wrongDetails();
        }
        Account account = accountRW.findByUsername(AccountRules.normaliseUsername(username));
        if (account == null || !hasher.matches(password, account.getSalt(), account.getPasswordHash())) {
            throw wrongDetails();
        }
        return account;
    }

    /** One message for every failed sign-in, so it never reveals which usernames exist. */
    private static InvalidCredentialsException wrongDetails() {
        return new InvalidCredentialsException("Wrong username or password.");
    }
}
