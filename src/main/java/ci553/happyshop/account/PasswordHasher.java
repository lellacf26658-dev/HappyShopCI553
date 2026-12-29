package ci553.happyshop.account;

import javax.crypto.SecretKeyFactory;
import javax.crypto.spec.PBEKeySpec;
import java.security.GeneralSecurityException;
import java.security.MessageDigest;
import java.security.SecureRandom;
import java.util.Base64;

/**
 * Turns passwords into salted hashes, and checks passwords against them.
 */
public class PasswordHasher {
    static final int DEFAULT_ITERATIONS = 600_000; // more rounds make guessing passwords slower

    private final int iterations;

    /** Creates a hasher with the default number of rounds. */
    public PasswordHasher() {
        this(DEFAULT_ITERATIONS);
    }

    /** Lets tests use fewer rounds, so they run quickly. */
    PasswordHasher(int iterations) {
        this.iterations = iterations;
    }

    /** Returns a new random salt as Base64 text. */
    public String generateSalt() {
        byte[] salt = new byte[16];
        new SecureRandom().nextBytes(salt);
        return Base64.getEncoder().encodeToString(salt);
    }

    /** Returns the hash of a password with the given salt, as Base64 text. */
    public String hash(String password, String salt) {
        try {
            PBEKeySpec spec = new PBEKeySpec(password.toCharArray(), Base64.getDecoder().decode(salt), iterations, 256);
            byte[] hash = SecretKeyFactory.getInstance("PBKDF2WithHmacSHA256").generateSecret(spec).getEncoded();
            return Base64.getEncoder().encodeToString(hash);
        } catch (GeneralSecurityException e) {
            throw new IllegalStateException("Password hashing is not available", e);
        }
    }

    /** Returns true if the password and salt produce the expected hash. */
    public boolean matches(String password, String salt, String expectedHash) {
        // MessageDigest.isEqual takes the same time wherever the first difference is
        return MessageDigest.isEqual(hash(password, salt).getBytes(), expectedHash.getBytes());
    }
}
