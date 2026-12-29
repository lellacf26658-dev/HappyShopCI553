package ci553.happyshop.storageAccess;

import ci553.happyshop.account.Account;
import ci553.happyshop.account.AccountStorageException;
import ci553.happyshop.account.Role;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * Stores accounts in the Derby database.
 *
 * Exception handling note: DerbyRW handles SQL errors locally by printing them. This class
 * throws AccountStorageException instead, because a hidden error would look like a wrong password.
 */
public class DerbyAccountRW implements AccountRW {

    /** Creates the account table. Shared by SetDatabase and the tests, so they cannot differ. */
    public static final String CREATE_TABLE_SQL = "CREATE TABLE AccountTable(" +
            "username VARCHAR(20) PRIMARY KEY," +
            "passwordHash VARCHAR(100) NOT NULL," +
            "salt VARCHAR(100) NOT NULL," +
            "role VARCHAR(10) NOT NULL," +
            "CHECK (role IN ('CUSTOMER', 'EMPLOYEE'))" +
            ")";

    private static final String DUPLICATE_KEY = "23505"; // standard SQL code: this primary key already exists

    private final String dbURL;

    /**
     * @param dbURL the JDBC address of the database; tests pass an in-memory one
     */
    public DerbyAccountRW(String dbURL) {
        this.dbURL = dbURL;
    }

    /** {@inheritDoc} */
    @Override
    public Account findByUsername(String username) {
        String sql = "SELECT * FROM AccountTable WHERE username = ?";
        try (Connection conn = DriverManager.getConnection(dbURL);
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, username); // a parameter is only ever data, which prevents SQL injection
            try (ResultSet rs = stmt.executeQuery()) {
                return rs.next() ? mapRowToAccount(rs) : null;
            }
        } catch (SQLException e) {
            throw new AccountStorageException("Could not read the account", e);
        }
    }

    /** {@inheritDoc} */
    @Override
    public boolean insertAccount(Account account) {
        String sql = "INSERT INTO AccountTable (username, passwordHash, salt, role) VALUES (?, ?, ?, ?)";
        try (Connection conn = DriverManager.getConnection(dbURL);
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, account.getUsername());
            stmt.setString(2, account.getPasswordHash());
            stmt.setString(3, account.getSalt());
            stmt.setString(4, account.getRole().name());
            stmt.executeUpdate();
            return true;
        } catch (SQLException e) {
            if (DUPLICATE_KEY.equals(e.getSQLState())) {
                return false;
            }
            throw new AccountStorageException("Could not save the account", e);
        }
    }

    /** Builds an Account from the current row, like mapRowToProduct() in DerbyRW. */
    private Account mapRowToAccount(ResultSet rs) throws SQLException {
        return new Account(rs.getString("username"), rs.getString("passwordHash"),
                rs.getString("salt"), Role.valueOf(rs.getString("role")));
    }
}
