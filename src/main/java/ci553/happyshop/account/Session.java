package ci553.happyshop.account;

/**
 * Remembers who is signed in to one window. Passed to models through their constructors
 * rather than being static, so two windows can have different users signed in.
 * SKELETON for the Red stage of TDD.
 */
public class Session {

    /** Stores the account that has just signed in. */
    public void signIn(Account account) {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    /** Forgets the signed-in account. */
    public void signOut() {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    /** Returns the signed-in account, or null if nobody is signed in. */
    public Account getAccount() {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    /** Returns true if someone is signed in. */
    public boolean isSignedIn() {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    /** Returns true if someone is signed in and has the given role. */
    public boolean hasRole(Role role) {
        throw new UnsupportedOperationException("Not implemented yet");
    }
}
