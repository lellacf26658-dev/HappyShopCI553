package ci553.happyshop.client.login;

import ci553.happyshop.account.Role;
import ci553.happyshop.account.Session;

/**
 * Role-based access: decides which windows a user gets after signing in.
 * It is given the actions to run rather than opening windows itself, so it needs no JavaFX.
 */
public class RoleNavigator {
    private final Session session;
    private final Runnable openCustomerClient;
    private final Runnable openStaffClients;

    /**
     * @param session            who is signed in
     * @param openCustomerClient opens the shop, for a CUSTOMER
     * @param openStaffClients   opens the picker, order dashboard and warehouse, for an EMPLOYEE
     */
    public RoleNavigator(Session session, Runnable openCustomerClient, Runnable openStaffClients) {
        this.session = session;
        this.openCustomerClient = openCustomerClient;
        this.openStaffClients = openStaffClients;
    }

    /** Opens the windows for the signed-in user's role, or nothing if nobody is signed in. */
    public void openClients() {
        if (session.hasRole(Role.EMPLOYEE)) {
            openStaffClients.run();
        } else if (session.hasRole(Role.CUSTOMER)) {
            openCustomerClient.run();
        }
    }
}
