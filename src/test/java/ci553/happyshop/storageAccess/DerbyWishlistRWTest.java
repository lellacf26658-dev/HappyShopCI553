package ci553.happyshop.storageAccess;

import ci553.happyshop.account.Account;
import ci553.happyshop.account.AccountStorageException;
import ci553.happyshop.account.Role;
import ci553.happyshop.catalogue.Product;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

/** Tests the real SQL in {@link DerbyWishlistRW}, using a Derby database that exists only in memory. */
class DerbyWishlistRWTest {
    private String dbURL;
    private DerbyWishlistRW wishlistRW;

    /** Creates a database with two products, two customers and empty wishlists. */
    @BeforeEach
    void setUp() throws SQLException {
        dbURL = "jdbc:derby:memory:" + UUID.randomUUID();
        try (Connection conn = DriverManager.getConnection(dbURL + ";create=true")) {
            conn.createStatement().executeUpdate("CREATE TABLE ProductTable(productID CHAR(4) PRIMARY KEY, " +
                    "description VARCHAR(100), unitPrice DOUBLE, image VARCHAR(100), inStock INT)");
        }
        execute("INSERT INTO ProductTable VALUES ('0001', 'TV', 269.00, '0001.jpg', 100)");
        execute("INSERT INTO ProductTable VALUES ('0002', 'Radio', 29.99, '0002.jpg', 5)");
        execute(DerbyAccountRW.CREATE_TABLE_SQL);
        DerbyAccountRW accountRW = new DerbyAccountRW(dbURL);
        accountRW.insertAccount(new Account("anna", "hash", "salt", Role.CUSTOMER));
        accountRW.insertAccount(new Account("ben", "hash", "salt", Role.CUSTOMER));

        wishlistRW = new DerbyWishlistRW(dbURL);
        wishlistRW.createTableIfMissing();
    }

    /** Frees the in-memory database. Derby reports a successful drop as an exception. */
    @AfterEach
    void tearDown() {
        assertThrows(SQLException.class, () -> DriverManager.getConnection(dbURL + ";drop=true"));
    }

    /** Runs one SQL statement on the test database. */
    private void execute(String sql) throws SQLException {
        try (Connection conn = DriverManager.getConnection(dbURL); Statement stmt = conn.createStatement()) {
            stmt.executeUpdate(sql);
        }
    }

    /** Returns the product IDs in a customer's wishlist. */
    private List<String> idsFor(String username) {
        return wishlistRW.findByUsername(username).stream().map(Product::getProductId).toList();
    }

    /** Added products are returned in ID order with their details. */
    @Test
    void add_savesProductWithDetails() {
        assertTrue(wishlistRW.add("anna", "0002"));
        assertTrue(wishlistRW.add("anna", "0001"));

        assertEquals(List.of("0001", "0002"), idsFor("anna"));
        Product radio = wishlistRW.findByUsername("anna").get(1);
        assertEquals("Radio", radio.getProductDescription());
        assertEquals("0002.jpg", radio.getProductImageName());
        assertEquals(29.99, radio.getUnitPrice());
        assertEquals(5, radio.getStockQuantity());
    }

    /** Adding the same product twice keeps only one. */
    @Test
    void add_duplicate_isRefused() {
        wishlistRW.add("anna", "0001");

        assertFalse(wishlistRW.add("anna", "0001"));

        assertEquals(List.of("0001"), idsFor("anna"));
    }

    /** Customers have separate wishlists, even when they save the same product. */
    @Test
    void wishlists_areSeparateForEachCustomer() {
        wishlistRW.add("anna", "0001");
        assertTrue(idsFor("ben").isEmpty());

        wishlistRW.add("ben", "0001");
        wishlistRW.remove("anna", "0001");

        assertTrue(idsFor("anna").isEmpty());
        assertEquals(List.of("0001"), idsFor("ben"));
    }

    /** Removing reports whether anything was there. */
    @Test
    void remove_onlySucceedsOnce() {
        wishlistRW.add("anna", "0001");

        assertTrue(wishlistRW.remove("anna", "0001"));
        assertFalse(wishlistRW.remove("anna", "0001"));

        assertTrue(idsFor("anna").isEmpty());
    }

    /** The warehouse can still delete a product that is in someone's wishlist. */
    @Test
    void deletingProduct_removesItFromWishlists() throws SQLException {
        wishlistRW.add("anna", "0001");

        execute("DELETE FROM ProductTable WHERE productID = '0001'");

        assertTrue(idsFor("anna").isEmpty());
    }

    /** Creating the table again is harmless and keeps what is saved. */
    @Test
    void createTableIfMissing_whenTableExists_keepsWishlists() {
        wishlistRW.add("anna", "0001");

        wishlistRW.createTableIfMissing();

        assertEquals(List.of("0001"), idsFor("anna"));
    }

    /** An unknown product is reported as an error, not mistaken for a duplicate. */
    @Test
    void add_unknownProduct_throwsStorageException() {
        assertThrows(AccountStorageException.class, () -> wishlistRW.add("anna", "9999"));
    }

    /** A missing database is reported, not shown as an empty wishlist. */
    @Test
    void missingDatabase_throwsStorageException() {
        DerbyWishlistRW broken = new DerbyWishlistRW("jdbc:derby:memory:missing-" + UUID.randomUUID());

        assertThrows(AccountStorageException.class, broken::createTableIfMissing);
        assertThrows(AccountStorageException.class, () -> broken.findByUsername("anna"));
        assertThrows(AccountStorageException.class, () -> broken.add("anna", "0001"));
        assertThrows(AccountStorageException.class, () -> broken.remove("anna", "0001"));
    }
}
