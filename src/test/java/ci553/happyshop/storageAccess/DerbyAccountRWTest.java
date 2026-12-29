package ci553.happyshop.storageAccess;

import ci553.happyshop.account.Account;
import ci553.happyshop.account.AccountStorageException;
import ci553.happyshop.account.Role;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests the real SQL in {@link DerbyAccountRW}, using a Derby database that exists only
 * in memory. The happyShopDB folder is never touched.
 */
class DerbyAccountRWTest {
    private String dbURL;
    private DerbyAccountRW accountRW;

    /** Creates a new, empty in-memory database with the account table. */
    @BeforeEach
    void setUp() throws SQLException {
        dbURL = "jdbc:derby:memory:" + UUID.randomUUID();
        try (Connection conn = DriverManager.getConnection(dbURL + ";create=true");
             Statement stmt = conn.createStatement()) {
            stmt.executeUpdate(DerbyAccountRW.CREATE_TABLE_SQL);
        }
        accountRW = new DerbyAccountRW(dbURL);
    }

    /** Frees the in-memory database. Derby reports a successful drop as an exception. */
    @AfterEach
    void tearDown() {
        assertThrows(SQLException.class, () -> DriverManager.getConnection(dbURL + ";drop=true"));
    }

    /** Every field survives being saved and loaded, for both roles. */
    @ParameterizedTest
    @EnumSource(Role.class)
    void insertThenFind_returnsSameDetails(Role role) {
        assertTrue(accountRW.insertAccount(new Account("anna", "hash", "salt", role)));

        Account found = accountRW.findByUsername("anna");

        assertEquals("anna", found.getUsername());
        assertEquals("hash", found.getPasswordHash());
        assertEquals("salt", found.getSalt());
        assertEquals(role, found.getRole());
    }

    /** An unknown username gives null, like DatabaseRW.searchProductById(). */
    @Test
    void find_unknownUsername_returnsNull() {
        assertNull(accountRW.findByUsername("nobody"));
    }

    /** A duplicate is refused and the first account is kept. */
    @Test
    void insert_duplicateUsername_returnsFalseAndKeepsOriginal() {
        accountRW.insertAccount(new Account("anna", "first-hash", "salt", Role.CUSTOMER));

        assertFalse(accountRW.insertAccount(new Account("anna", "second-hash", "salt", Role.EMPLOYEE)));

        assertEquals("first-hash", accountRW.findByUsername("anna").getPasswordHash());
    }

    /** SQL typed as a username is treated as plain text (error guessing: SQL injection). */
    @Test
    void find_sqlInjectionText_findsNothing() {
        accountRW.insertAccount(new Account("anna", "hash", "salt", Role.CUSTOMER));

        assertNull(accountRW.findByUsername("' OR '1'='1"));
    }

    /** A missing database is reported, not mistaken for "no such user" or "username taken". */
    @Test
    void missingDatabase_throwsStorageException() {
        DerbyAccountRW broken = new DerbyAccountRW("jdbc:derby:memory:missing-" + UUID.randomUUID());

        assertThrows(AccountStorageException.class, () -> broken.findByUsername("anna"));
        assertThrows(AccountStorageException.class,
                () -> broken.insertAccount(new Account("anna", "hash", "salt", Role.CUSTOMER)));
    }
}
