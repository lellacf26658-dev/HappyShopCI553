package ci553.happyshop.account;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.util.Base64;

import static org.junit.jupiter.api.Assertions.*;

/** Unit tests for {@link PasswordHasher}. */
class PasswordHasherTest {
    private static final String PASSWORD = "test-password";

    private final PasswordHasher hasher = new PasswordHasher(1_000); // few rounds, so tests are fast

    /** Signing in relies on being able to repeat the hash. */
    @Test
    void hash_samePasswordAndSalt_givesSameHash() {
        String salt = hasher.generateSalt();

        assertEquals(hasher.hash(PASSWORD, salt), hasher.hash(PASSWORD, salt));
    }

    /** Two people with the same password must not have the same hash. */
    @Test
    void hash_differentSalt_givesDifferentHash() {
        assertNotEquals(hasher.hash(PASSWORD, hasher.generateSalt()),
                hasher.hash(PASSWORD, hasher.generateSalt()));
    }

    /** A salt is 16 random bytes, so two should never be equal. */
    @Test
    void generateSalt_gives16BytesAndIsDifferentEachTime() {
        String salt = hasher.generateSalt();

        assertEquals(16, Base64.getDecoder().decode(salt).length);
        assertNotEquals(salt, hasher.generateSalt());
    }

    /** The hash is 256 bits and does not contain the password. */
    @Test
    void hash_is256BitsAndDoesNotContainPassword() {
        String hash = hasher.hash(PASSWORD, hasher.generateSalt());

        assertEquals(32, Base64.getDecoder().decode(hash).length);
        assertFalse(hash.contains(PASSWORD));
    }

    /** The correct password is accepted. */
    @Test
    void matches_correctPassword_returnsTrue() {
        String salt = hasher.generateSalt();

        assertTrue(hasher.matches(PASSWORD, salt, hasher.hash(PASSWORD, salt)));
    }

    /** Wrong passwords are rejected, including near misses (error guessing). */
    @ParameterizedTest(name = "\"{0}\" is rejected")
    @ValueSource(strings = {"wrong-password", "Test-password", "test-password ", "test-passwor", ""})
    void matches_wrongPassword_returnsFalse(String wrong) {
        String salt = hasher.generateSalt();

        assertFalse(hasher.matches(wrong, salt, hasher.hash(PASSWORD, salt)));
    }
}
