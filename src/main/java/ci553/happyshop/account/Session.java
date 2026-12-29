package ci553.happyshop.account;

/**
 * Remembers who is signed in to one window. Passed to models through their constructors
 * rather than being static, so two windows can have different users signed in.
 */
public class Session {
    private Account account; // null when nobody is signed in

    /** Stores the account that has just signed in. */
    public void signIn(Account account) {
        this.account = account;
    }

    /** Forgets the signed-in account. */
    public void signOut() {
        account = null;
    }

    /** Returns the signed-in account, or null if nobody is signed in. */
    public Account getAccount() {
        return account;
    }

    /** Returns true if someone is signed in. */
    public boolean isSignedIn() {
        return account != null;
    }

    /** Returns true if someone is signed in and has the given role. */
    public boolean hasRole(Role role) {
        return account != null && account.getRole() == role;
    }
}
