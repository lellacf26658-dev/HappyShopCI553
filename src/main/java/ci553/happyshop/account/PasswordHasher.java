package ci553.happyshop.account;

/**
 * Turns passwords into salted hashes, and checks passwords against them.
 * SKELETON for the Red stage of TDD: the tests compile, but nothing works yet.
 */
public class PasswordHasher {
    static final int DEFAULT_ITERATIONS = 600_000; // more rounds make guessing passwords slower

    /** Creates a hasher with the default number of rounds. */
    public PasswordHasher() {
        this(DEFAULT_ITERATIONS);
    }

    /** Lets tests use fewer rounds, so they run quickly. */
    PasswordHasher(int iterations) {
    }

    /** Returns a new random salt as Base64 text. */
    public String generateSalt() {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    /** Returns the hash of a password with the given salt, as Base64 text. */
    public String hash(String password, String salt) {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    /** Returns true if the password and salt produce the expected hash. */
    public boolean matches(String password, String salt, String expectedHash) {
        throw new UnsupportedOperationException("Not implemented yet");
    }
}
