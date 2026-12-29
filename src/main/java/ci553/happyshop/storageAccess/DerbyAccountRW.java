package ci553.happyshop.storageAccess;

import ci553.happyshop.account.Account;

/**
 * Stores accounts in the Derby database.
 * SKELETON for the Red stage of TDD.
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

    /**
     * @param dbURL the JDBC address of the database; tests pass an in-memory one
     */
    public DerbyAccountRW(String dbURL) {
    }

    @Override
    public Account findByUsername(String username) {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    @Override
    public boolean insertAccount(Account account) {
        throw new UnsupportedOperationException("Not implemented yet");
    }
}
