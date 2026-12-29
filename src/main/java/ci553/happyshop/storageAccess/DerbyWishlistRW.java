package ci553.happyshop.storageAccess;

import ci553.happyshop.account.AccountStorageException;
import ci553.happyshop.catalogue.Product;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/**
 * Stores wishlists in the Derby database, one row for each product in each customer's wishlist.
 */
public class DerbyWishlistRW implements WishlistRW {

    /**
     * Creates the wishlist table. The primary key is the username and product together, so the
     * same product cannot be saved twice for one customer. ON DELETE CASCADE removes the rows
     * when the product is deleted; without it, the warehouse could not delete that product.
     */
    public static final String CREATE_TABLE_SQL = "CREATE TABLE WishlistTable(" +
            "username VARCHAR(20) NOT NULL REFERENCES AccountTable(username) ON DELETE CASCADE," +
            "productID CHAR(4) NOT NULL REFERENCES ProductTable(productID) ON DELETE CASCADE," +
            "PRIMARY KEY (username, productID)" +
            ")";

    private static final String DUPLICATE_KEY = "23505";        // standard SQL code: this row already exists
    private static final String TABLE_ALREADY_EXISTS = "X0Y32"; // Derby's own code

    private final String dbURL;

    /**
     * @param dbURL the JDBC address of the database; tests pass an in-memory one
     */
    public DerbyWishlistRW(String dbURL) {
        this.dbURL = dbURL;
    }

    /**
     * Adds the wishlist table to a database made before wishlists existed. This avoids having to
     * run SetDatabase again, which would delete every account. Does nothing if the table is there.
     */
    public void createTableIfMissing() {
        try (Connection conn = DriverManager.getConnection(dbURL);
             Statement stmt = conn.createStatement()) {
            stmt.executeUpdate(CREATE_TABLE_SQL);
        } catch (SQLException e) {
            if (!TABLE_ALREADY_EXISTS.equals(e.getSQLState())) {
                throw new AccountStorageException("Could not create the wishlist table", e);
            }
        }
    }

    /** {@inheritDoc} */
    @Override
    public List<Product> findByUsername(String username) {
        // Joining to ProductTable means prices and stock are always up to date
        String sql = "SELECT p.* FROM WishlistTable w JOIN ProductTable p ON w.productID = p.productID " +
                "WHERE w.username = ? ORDER BY p.productID";
        List<Product> products = new ArrayList<>();
        try (Connection conn = DriverManager.getConnection(dbURL);
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, username);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    products.add(new Product(rs.getString("productID"), rs.getString("description"),
                            rs.getString("image"), rs.getDouble("unitPrice"), rs.getInt("inStock")));
                }
            }
        } catch (SQLException e) {
            throw new AccountStorageException("Could not read the wishlist", e);
        }
        return products;
    }

    /** {@inheritDoc} */
    @Override
    public boolean add(String username, String productId) {
        try {
            update("INSERT INTO WishlistTable (username, productID) VALUES (?, ?)", username, productId);
            return true;
        } catch (SQLException e) {
            if (DUPLICATE_KEY.equals(e.getSQLState())) {
                return false;
            }
            throw new AccountStorageException("Could not add to the wishlist", e);
        }
    }

    /** {@inheritDoc} */
    @Override
    public boolean remove(String username, String productId) {
        try {
            return update("DELETE FROM WishlistTable WHERE username = ? AND productID = ?", username, productId) > 0;
        } catch (SQLException e) {
            throw new AccountStorageException("Could not remove from the wishlist", e);
        }
    }

    /** Runs a change for one customer and product, and returns how many rows it affected. */
    private int update(String sql, String username, String productId) throws SQLException {
        try (Connection conn = DriverManager.getConnection(dbURL);
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, username);
            stmt.setString(2, productId);
            return stmt.executeUpdate();
        }
    }
}
