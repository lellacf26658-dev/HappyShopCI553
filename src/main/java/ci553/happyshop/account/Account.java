package ci553.happyshop.account;

/**
 * A user account. It never holds the plain-text password, only a salted hash of it.
 * Accounts are immutable (final fields, no setters), so a role cannot be changed after creation.
 */
public class Account {
    private final String username;
    private final String passwordHash; // Base64 text
    private final String salt;         // Base64 text, different for every account
    private final Role role;

    /**
     * Creates an account from values that have already been validated and hashed.
     *
     * @param username     the unique username
     * @param passwordHash the salted password hash, never the password itself
     * @param salt         the random salt used to make the hash
     * @param role         what the user is allowed to do
     */
    public Account(String username, String passwordHash, String salt, Role role) {
        this.username = username;
        this.passwordHash = passwordHash;
        this.salt = salt;
        this.role = role;
    }

    public String getUsername() { return username; }
    public String getPasswordHash() { return passwordHash; }
    public String getSalt() { return salt; }
    public Role getRole() { return role; }

    /** Leaves out the hash and salt, so printing an account cannot leak them. */
    @Override
    public String toString() {
        return username + " (" + role + ")";
    }
}
