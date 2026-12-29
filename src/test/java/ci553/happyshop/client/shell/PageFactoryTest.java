package ci553.happyshop.client.shell;

import ci553.happyshop.account.Account;
import ci553.happyshop.account.Role;
import ci553.happyshop.account.Session;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;
import org.junit.jupiter.api.Test;

import java.util.EnumSet;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests the role rules in {@link PageFactory} and its subclasses.
 * Every combination of role and page is checked (decision table testing).
 */
class PageFactoryTest {
    private static final Set<Page> GUEST_PAGES =
            EnumSet.of(Page.LOGIN, Page.SHOP, Page.TROLLEY, Page.RECEIPT);
    private static final Set<Page> CUSTOMER_PAGES =
            EnumSet.of(Page.SHOP, Page.TROLLEY, Page.RECEIPT, Page.ACCOUNT, Page.ORDERS, Page.WISHLIST);
    private static final Set<Page> STAFF_PAGES =
            EnumSet.of(Page.WAREHOUSE, Page.PICKER, Page.ORDER_DASHBOARD);

    private final FakePageBuilder shopPages = new FakePageBuilder();
    private final FakePageBuilder staffPages = new FakePageBuilder();

    /** Returns the factory for a role; null means a guest. */
    private PageFactory factoryFor(Role role) {
        Session session = new Session();
        if (role != null) {
            session.signIn(new Account("anna", "hash", "salt", role));
        }
        return PageFactory.forSession(session, shopPages, staffPages);
    }

    /** Checks that a page is built by the right builder if it is expected, and otherwise refused. */
    private void assertOpensOnly(Set<Page> expected, PageFactory factory, Page page) throws PageNotAllowedException {
        assertEquals(expected.contains(page), factory.allows(page));
        if (expected.contains(page)) {
            FakePageBuilder builder = STAFF_PAGES.contains(page) ? staffPages : shopPages;
            assertSame(factory.openPage(page), builder.latest.get(page));
        } else {
            assertThrows(PageNotAllowedException.class, () -> factory.openPage(page));
            assertTrue(shopPages.requested.isEmpty() && staffPages.requested.isEmpty(), "a refused page was built");
        }
    }

    /** Each role gets its own subclass, which is the point of the Factory Method pattern. */
    @Test
    void forSession_choosesFactoryByRole() {
        assertInstanceOf(GuestPageFactory.class, factoryFor(null));
        assertInstanceOf(CustomerPageFactory.class, factoryFor(Role.CUSTOMER));
        assertInstanceOf(EmployeePageFactory.class, factoryFor(Role.EMPLOYEE));
    }

    /** Guests can shop and sign in, and nothing else. */
    @ParameterizedTest
    @EnumSource(Page.class)
    void guestPages(Page page) throws PageNotAllowedException {
        assertOpensOnly(GUEST_PAGES, factoryFor(null), page);
    }

    /** Customers can shop and see their account, but never a staff page. */
    @ParameterizedTest
    @EnumSource(Page.class)
    void customerPages(Page page) throws PageNotAllowedException {
        assertOpensOnly(CUSTOMER_PAGES, factoryFor(Role.CUSTOMER), page);
    }

    /** Employees have everything a customer has, and the staff pages. */
    @ParameterizedTest
    @EnumSource(Page.class)
    void employeePages(Page page) throws PageNotAllowedException {
        Set<Page> expected = EnumSet.copyOf(CUSTOMER_PAGES);
        expected.addAll(STAFF_PAGES);

        assertOpensOnly(expected, factoryFor(Role.EMPLOYEE), page);
    }

    /** The message tells a guest what to do; signing in again would not help a customer. */
    @Test
    void refusalMessage_dependsOnRole() {
        assertEquals("Please sign in to open that page.",
                assertThrows(PageNotAllowedException.class, () -> factoryFor(null).openPage(Page.PICKER)).getMessage());
        assertEquals("Your account cannot open that page.",
                assertThrows(PageNotAllowedException.class,
                        () -> factoryFor(Role.CUSTOMER).openPage(Page.PICKER)).getMessage());
        assertEquals(List.of(), staffPages.requested);
    }
}
