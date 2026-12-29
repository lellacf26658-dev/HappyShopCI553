package ci553.happyshop.account;

import java.util.Locale;

/**
 * The rules a username and password must follow. Kept apart from AccountService so each class
 * has one job, and so SetDatabase can apply the same password rule to the employee account.
 *
 * The checks are here rather than inside the exception classes: an exception only reports a
 * problem, and does not decide whether there is one.
 */
public final class AccountRules {
    public static final int MIN_USERNAME_LENGTH = 3;
    public static final int MAX_USERNAME_LENGTH = 20; // must fit the username column in AccountTable
    public static final int MIN_PASSWORD_LENGTH = 8;
    public static final int MAX_PASSWORD_LENGTH = 64;

    private static final String ALLOWED_USERNAME_CHARACTERS = "[a-z0-9_]+"; // checked after lower-casing

    /** Not meant to be created: every method is static and depends only on its parameters. */
    private AccountRules() {
        throw new UnsupportedOperationException("AccountRules is a utility class");
    }

    /**
     * Puts a username into the form that is stored, so " Anna " and "anna" are the same user.
     * Used by both sign-up and sign-in, so they always agree.
     *
     * @param username the username as typed; not null
     * @return the username without outside spaces, in lower case
     */
    public static String normaliseUsername(String username) {
        return username.trim().toLowerCase(Locale.ROOT); // ROOT: same result in every country's settings
    }

    /**
     * Checks a normalised username.
     *
     * @param username the result of normaliseUsername()
     * @throws InvalidUsernameException with a message for the user, if a rule is broken
     */
    public static void checkUsername(String username) throws InvalidUsernameException {
        if (username.isBlank()) {
            throw new InvalidUsernameException("Please enter a username.");
        }
        if (!hasLengthBetween(username, MIN_USERNAME_LENGTH, MAX_USERNAME_LENGTH)
                || !username.matches(ALLOWED_USERNAME_CHARACTERS)) {
            throw new InvalidUsernameException(String.format(
                    "Username must be %d to %d letters, numbers or underscores.",
                    MIN_USERNAME_LENGTH, MAX_USERNAME_LENGTH));
        }
    }

    /**
     * Checks a password. Passwords are never trimmed or lower-cased: every character counts.
     *
     * @param password the password as typed; may be null
     * @throws InvalidPasswordException with a message for the user, if a rule is broken
     */
    public static void checkPassword(String password) throws InvalidPasswordException {
        if (password == null || password.isBlank()) {
            throw new InvalidPasswordException("Please enter a password.");
        }
        if (!hasLengthBetween(password, MIN_PASSWORD_LENGTH, MAX_PASSWORD_LENGTH)) {
            throw new InvalidPasswordException(String.format(
                    "Password must be %d to %d characters long.", MIN_PASSWORD_LENGTH, MAX_PASSWORD_LENGTH));
        }
    }

    /** Returns true if the text length is within the limits; both limits are allowed. */
    private static boolean hasLengthBetween(String text, int min, int max) {
        return text.length() >= min && text.length() <= max;
    }
}
