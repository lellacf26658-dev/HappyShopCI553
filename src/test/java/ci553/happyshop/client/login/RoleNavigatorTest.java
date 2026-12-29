package ci553.happyshop.client.login;

import ci553.happyshop.account.Account;
import ci553.happyshop.account.Role;
import ci553.happyshop.account.Session;
import org.junit.jupiter.api.Test;

import static org.mockito.Mockito.*;

/** Tests role-based access: which windows open for each kind of user. */
class RoleNavigatorTest {
    private final Session session = new Session();
    private final Runnable openCustomer = mock(Runnable.class);
    private final Runnable openStaff = mock(Runnable.class);
    private final RoleNavigator navigator = new RoleNavigator(session, openCustomer, openStaff);

    /** A customer gets the shop and never the staff windows. */
    @Test
    void customer_opensCustomerClientOnly() {
        session.signIn(new Account("anna", "hash", "salt", Role.CUSTOMER));

        navigator.openClients();

        verify(openCustomer).run();
        verify(openStaff, never()).run();
    }

    /** An employee gets the staff windows and not the shop. */
    @Test
    void employee_opensStaffClientsOnly() {
        session.signIn(new Account("employee", "hash", "salt", Role.EMPLOYEE));

        navigator.openClients();

        verify(openStaff).run();
        verify(openCustomer, never()).run();
    }

    /** With nobody signed in, nothing opens. */
    @Test
    void nobodySignedIn_opensNothing() {
        navigator.openClients();

        verifyNoInteractions(openCustomer, openStaff);
    }
}
