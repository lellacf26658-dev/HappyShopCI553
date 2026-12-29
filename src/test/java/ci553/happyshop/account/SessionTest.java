package ci553.happyshop.account;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

/** State-based tests for {@link Session}. */
class SessionTest {
    private final Account customer = new Account("anna", "hash", "salt", Role.CUSTOMER);
    private final Session session = new Session();

    /** Nobody is signed in at first, so no role is allowed. */
    @Test
    void newSession_hasNoAccountAndNoRole() {
        assertFalse(session.isSignedIn());
        assertNull(session.getAccount());
        assertFalse(session.hasRole(Role.CUSTOMER));
        assertFalse(session.hasRole(Role.EMPLOYEE));
    }

    /** A customer has the CUSTOMER role only. */
    @Test
    void signIn_customer_hasCustomerRoleOnly() {
        session.signIn(customer);

        assertTrue(session.isSignedIn());
        assertSame(customer, session.getAccount());
        assertTrue(session.hasRole(Role.CUSTOMER));
        assertFalse(session.hasRole(Role.EMPLOYEE));
    }

    /** Signing out removes the account and its role. */
    @Test
    void signOut_clearsAccountAndRole() {
        session.signIn(customer);

        session.signOut();

        assertFalse(session.isSignedIn());
        assertNull(session.getAccount());
        assertFalse(session.hasRole(Role.CUSTOMER));
    }

    /** Two windows can have different users, because a session is not static. */
    @Test
    void twoSessions_areIndependent() {
        Session otherWindow = new Session();

        session.signIn(customer);

        assertTrue(session.isSignedIn());
        assertFalse(otherWindow.isSignedIn());
    }
}
