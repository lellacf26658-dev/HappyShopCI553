package ci553.happyshop.account;

import ci553.happyshop.storageAccess.AccountRW;

import java.util.HashMap;
import java.util.Map;

/**
 * An in-memory stand-in for the database, in the same style as FakeDatabaseRW.
 * It really stores accounts, so tests can check what was saved.
 */
public class FakeAccountRW implements AccountRW {
    private final Map<String, Account> accounts = new HashMap<>();

    @Override
    public Account findByUsername(String username) {
        return accounts.get(username);
    }

    @Override
    public boolean insertAccount(Account account) {
        return accounts.putIfAbsent(account.getUsername(), account) == null;
    }

    /** Lets tests check how many accounts were saved. */
    public int size() {
        return accounts.size();
    }
}
