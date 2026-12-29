package ci553.happyshop.storageAccess;

import ci553.happyshop.account.Account;

/**
 * The contract for reading and saving accounts.
 *
 * Kept separate from DatabaseRW (Interface Segregation Principle): product clients do not
 * need account methods, and signing in does not need product methods.
 *
 * Both methods throw AccountStorageException if the storage itself fails.
 */
public interface AccountRW {

    /**
     * Finds an account by its exact username.
     *
     * @param username the username to look for
     * @return the account, or null if there is none
     */
    Account findByUsername(String username);

    /**
     * Saves a new account.
     *
     * @param account the account to save
     * @return true if saved; false if the username already exists (nothing is changed)
     */
    boolean insertAccount(Account account);
}
