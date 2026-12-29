package ci553.happyshop.account;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * Turns passwords into salted hashes, and checks passwords against them.
 *
 * - Hash: a one-way calculation, so the password cannot be worked back from what is saved.
 * - Salt: random data mixed into each password, so equal passwords have different hashes.
 * - Iterations: PBKDF2 repeats the calculation many times. One sign-in is still quick,
 *   but guessing millions of passwords becomes very slow.
 *
 * Salts and hashes are bytes, stored as Base64 text so they fit in ordinary database columns.
 */
public class PasswordHasher {
    static final int DEFAULT_ITERATIONS = 600_000;

    private static final String ALGORITHM = "PBKDF2WithHmacSHA256";
    private static final int SALT_BYTES = 16;
    private static final int HASH_BITS = 256;

    private final SecureRandom random = new SecureRandom(); // unlike Random, its values cannot be predicted
    private final int iterations;

    /** Creates a hasher with the default number of iterations. */
    public PasswordHasher() {
        this(DEFAULT_ITERATIONS);
    }

    /**
     * Lets tests use fewer iterations, so they run quickly.
     *
     * @param iterations how many times to repeat the calculation
     */
    PasswordHasher(int iterations) {
        this.iterations = iterations;
    }

    /**
     * Creates a new random salt. Every account needs its own.
     *
     * @return the salt as Base64 text
     */
    public String generateSalt() {
        byte[] salt = new byte[SALT_BYTES];
        random.nextBytes(salt);
        return Base64.getEncoder().encodeToString(salt);
    }

    /**
     * Hashes a password. The same password and salt always give the same hash.
     *
     * @param password the plain-text password
     * @param salt     the account's salt, as Base64 text
     * @return the hash as Base64 text
     */
    public String hash(String password, String salt) {
        PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), Base64.getDecoder().decode(salt),
                iterations, HASH_BITS);
        try {
            byte[] hash = SecretKeyFactory.getInstance(ALGORITHM).generateSecret(spec).getEncoded();
            return Base64.getEncoder().encodeToString(hash);
        } catch (GeneralSecurityException e) {
            // Every standard Java version includes this algorithm, so callers cannot usefully handle this
            throw new IllegalStateException("Password hashing is not available", e);
        } finally {
            spec.clearPassword(); // do not leave this copy of the password in memory
        }
    }

    /**
     * Checks a password by hashing it with the same salt and comparing the results.
     *
     * @param password     the password as typed
     * @param salt         the account's salt
     * @param expectedHash the account's saved hash
     * @return true if the password is correct
     */
    public boolean matches(String password, String salt, String expectedHash) {
        // String.equals() stops at the first difference, so its timing hints at how much was right.
        // MessageDigest.isEqual() takes the same time wherever the difference is.
        return MessageDigest.isEqual(hash(password, salt).getBytes(), expectedHash.getBytes());
    }
}
