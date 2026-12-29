package ci553.happyshop.client.shell;

import ci553.happyshop.account.Account;
import ci553.happyshop.account.Role;
import ci553.happyshop.account.Session;
import ci553.happyshop.client.shell.SidebarItem.Section;
import org.junit.jupiter.api.Test;

import java.util.Arrays;
import java.util.List;

import static ci553.happyshop.client.shell.SidebarItem.*;
import static org.junit.jupiter.api.Assertions.*;

/** Tests the sidebar's open state and which items each user sees, using the real role rules. */
class SidebarModelTest {
    private final Session session = new Session();
    private final NavigationModel navigation =
            new NavigationModel(session, new FakePageBuilder(), new FakePageBuilder(), () -> { });
    private final SidebarModel sidebar = new SidebarModel(session, navigation::isAllowed);

    private void signInAs(Role role) {
        session.signIn(new Account("anna", "hash", "salt", role));
    }

    /** Returns every item shown, from top to bottom. */
    private List<SidebarItem> allItems() {
        return Arrays.stream(Section.values()).flatMap(section -> sidebar.getItems(section).stream()).toList();
    }

    /** The sidebar starts closed, and the menu button opens and closes it. */
    @Test
    void toggle_opensThenCloses() {
        assertFalse(sidebar.isOpen());

        sidebar.toggle();
        assertTrue(sidebar.isOpen());

        sidebar.toggle();
        assertFalse(sidebar.isOpen());
    }

    /** Clicking outside closes it, and never opens it. */
    @Test
    void close_alwaysLeavesItClosed() {
        sidebar.toggle();

        sidebar.close();
        assertFalse(sidebar.isOpen());

        sidebar.close();
        assertFalse(sidebar.isOpen());
    }

    /** Guests are offered Sign in instead of pages that would be refused. */
    @Test
    void guest_seesSignInOnly() {
        assertEquals(List.of(SIGN_IN, SHUT_DOWN), allItems());
    }

    /** Customers see their account items, with no Staff section. */
    @Test
    void customer_hasNoStaffSection() {
        signInAs(Role.CUSTOMER);

        assertEquals(List.of(ACCOUNT, ORDERS, WISHLIST, LOG_OUT, SHUT_DOWN), allItems());
        assertTrue(sidebar.getItems(Section.STAFF).isEmpty());
    }

    /** Only employees see the Staff section, in the same order as the wireframe. */
    @Test
    void employee_hasStaffSection() {
        signInAs(Role.EMPLOYEE);

        assertEquals(List.of(WAREHOUSE, PICKER, ORDER_DASHBOARD), sidebar.getItems(Section.STAFF));
        assertEquals(List.of(ACCOUNT, ORDERS, WISHLIST, WAREHOUSE, PICKER, ORDER_DASHBOARD, LOG_OUT, SHUT_DOWN),
                allItems());
    }

    /** The items follow the session, so the Staff section goes as soon as an employee logs out. */
    @Test
    void staffSection_disappearsAfterLogout() {
        signInAs(Role.EMPLOYEE);
        session.signOut();

        assertTrue(sidebar.getItems(Section.STAFF).isEmpty());
    }
}
