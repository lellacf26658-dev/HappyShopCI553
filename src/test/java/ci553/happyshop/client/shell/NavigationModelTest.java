package ci553.happyshop.client.shell;

import ci553.happyshop.account.Account;
import ci553.happyshop.account.Role;
import ci553.happyshop.account.Session;
import ci553.happyshop.catalogue.Product;
import ci553.happyshop.client.customer.CustomerModel;
import ci553.happyshop.client.customer.CustomerView;
import ci553.happyshop.storageAccess.DatabaseRW;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.EnumSource;

import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/** Tests moving between pages, signing in and logging out. The pages and window are mocks. */
class NavigationModelTest {
    private final Session session = new Session();
    private final FakePageBuilder shopPages = new FakePageBuilder();
    private final FakePageBuilder staffPages = new FakePageBuilder();
    private final ShellView mockShell = mock(ShellView.class);
    private CustomerModel cusModel; // a real model, to prove that logging out really empties the trolley
    private NavigationModel navigation;

    /** Starts as a guest on the shop page. */
    @BeforeEach
    void setUp() throws PageNotAllowedException {
        cusModel = new CustomerModel(mock(DatabaseRW.class), session);
        cusModel.cusView = mock(CustomerView.class);
        navigation = new NavigationModel(session, shopPages, staffPages, cusModel::logout);
        navigation.shellView = mockShell;
        navigation.open(Page.SHOP);
    }

    private void signInAs(Role role) {
        session.signIn(new Account("anna", "hash", "salt", role));
        navigation.onSignedIn();
    }

    /** Opening a page shows it, after giving it the chance to refresh. */
    @Test
    void open_refreshesThenShowsPage() throws PageNotAllowedException {
        navigation.open(Page.TROLLEY);

        ShellPage trolley = shopPages.latest.get(Page.TROLLEY);
        var order = inOrder(trolley, mockShell);
        order.verify(trolley).onShown();
        order.verify(mockShell).showPage(Page.TROLLEY, trolley);
        assertEquals(Page.TROLLEY, navigation.getCurrentPage());
    }

    /** Guests are refused staff pages, and stay where they were. */
    @ParameterizedTest
    @EnumSource(value = Page.class, names = {"WAREHOUSE", "PICKER", "ORDER_DASHBOARD"})
    void guest_isRefusedStaffPages(Page page) {
        assertThrows(PageNotAllowedException.class, () -> navigation.open(page));

        assertEquals(Page.SHOP, navigation.getCurrentPage());
        assertTrue(staffPages.requested.isEmpty());
        verify(mockShell, never()).showPage(eq(page), any());
    }

    /** Customers are refused too, even though they are signed in. */
    @ParameterizedTest
    @EnumSource(value = Page.class, names = {"WAREHOUSE", "PICKER", "ORDER_DASHBOARD"})
    void customer_isRefusedStaffPages(Page page) {
        signInAs(Role.CUSTOMER);

        assertThrows(PageNotAllowedException.class, () -> navigation.open(page));

        assertEquals(Page.SHOP, navigation.getCurrentPage());
        assertTrue(staffPages.requested.isEmpty());
        verify(mockShell, never()).showPage(eq(page), any());
    }

    /** A staff page left open by an employee cannot be reached by the customer who signs in next. */
    @Test
    void customerAfterEmployee_cannotReachStaffPage() throws PageNotAllowedException {
        signInAs(Role.EMPLOYEE);
        navigation.open(Page.PICKER);
        navigation.logout();
        signInAs(Role.CUSTOMER);

        assertThrows(PageNotAllowedException.class, () -> navigation.open(Page.PICKER));
    }

    /** The role is checked again for a page that is already open, in case the session has ended. */
    @Test
    void openedStaffPage_isCheckedAgain() throws PageNotAllowedException {
        signInAs(Role.EMPLOYEE);
        navigation.open(Page.PICKER);
        session.signOut(); // signed out by something other than navigation.logout()

        assertThrows(PageNotAllowedException.class, () -> navigation.open(Page.PICKER));
    }

    /** Going back to a page reuses it, so a staff page would only register with OrderHub once. */
    @Test
    void reopeningPage_doesNotCreateItAgain() throws PageNotAllowedException {
        signInAs(Role.EMPLOYEE);

        navigation.open(Page.PICKER);
        navigation.open(Page.WAREHOUSE);
        navigation.open(Page.PICKER);

        assertEquals(List.of(Page.PICKER, Page.WAREHOUSE), staffPages.requested);
        verify(staffPages.latest.get(Page.PICKER), times(2)).onShown();
        verify(staffPages.latest.get(Page.PICKER), never()).onClosed();
    }

    /** A guest who signs in from the trolley goes back to it, and nothing in it is lost. */
    @Test
    void signingIn_returnsToPreviousPageAndKeepsTrolley() throws PageNotAllowedException {
        cusModel.getTrolley().addProduct(new Product("0001", "TV", "0001.jpg", 269.00, 100));
        navigation.open(Page.TROLLEY);
        navigation.open(Page.LOGIN);
        navigation.open(Page.LOGIN); // pressing Sign in twice must not make LOGIN the page to return to
        ShellPage login = shopPages.latest.get(Page.LOGIN);

        signInAs(Role.CUSTOMER);

        assertEquals(Page.TROLLEY, navigation.getCurrentPage());
        assertEquals(1, cusModel.getTrolley().getProducts().size());
        verify(login).onClosed();
    }

    /** Logging out clears the session and trolley, and returns to the shop as a guest. */
    @Test
    void logout_clearsSessionAndTrolleyAndShowsShop() throws PageNotAllowedException {
        signInAs(Role.CUSTOMER);
        cusModel.getTrolley().addProduct(new Product("0001", "TV", "0001.jpg", 269.00, 100));
        navigation.open(Page.ACCOUNT);

        assertTrue(navigation.logout());

        assertFalse(session.isSignedIn());
        assertTrue(cusModel.getTrolley().getProducts().isEmpty());
        assertEquals(Page.SHOP, navigation.getCurrentPage());
        assertThrows(PageNotAllowedException.class, () -> navigation.open(Page.ACCOUNT));
    }

    /** Logging out closes every page once, which is when staff pages stop observing OrderHub. */
    @Test
    void logout_closesEveryPageOnce() throws PageNotAllowedException {
        signInAs(Role.EMPLOYEE);
        navigation.open(Page.PICKER);
        navigation.open(Page.ORDER_DASHBOARD);
        ShellPage shop = shopPages.latest.get(Page.SHOP);

        navigation.logout();

        verify(staffPages.latest.get(Page.PICKER)).onClosed();
        verify(staffPages.latest.get(Page.ORDER_DASHBOARD)).onClosed();
        verify(shop).onClosed();
        assertNotSame(shop, shopPages.latest.get(Page.SHOP)); // the guest gets a new shop page
    }

    /** An unfinished picker order blocks logging out from any page, and nothing is lost. */
    @Test
    void logout_withUnfinishedOrder_isRefused() throws PageNotAllowedException {
        signInAs(Role.EMPLOYEE);
        navigation.open(Page.PICKER);
        ShellPage picker = staffPages.latest.get(Page.PICKER);
        when(picker.getLogoutProblem()).thenReturn("Finish the order first.");
        navigation.open(Page.SHOP);

        assertFalse(navigation.logout());

        assertTrue(session.isSignedIn());
        verify(mockShell).showMessage("Finish the order first.");
        verify(picker, never()).onClosed();
    }

    /** Switching account is logging out and signing in again: each user gets new pages. */
    @Test
    void switchingAccount_givesNewPages() throws PageNotAllowedException {
        signInAs(Role.CUSTOMER);
        navigation.open(Page.ACCOUNT);
        ShellPage firstAccountPage = shopPages.latest.get(Page.ACCOUNT);
        navigation.logout();
        navigation.open(Page.LOGIN);

        signInAs(Role.EMPLOYEE);
        navigation.open(Page.ACCOUNT);

        assertNotSame(firstAccountPage, shopPages.latest.get(Page.ACCOUNT));
    }

    /** A page is told when the user leaves it, e.g. so the login page can forget the password. */
    @Test
    void leavingPage_hidesItOnce() throws PageNotAllowedException {
        navigation.open(Page.LOGIN);
        navigation.open(Page.LOGIN); // the same page again, so it has not been left
        ShellPage login = shopPages.latest.get(Page.LOGIN);
        verify(login, never()).onHidden();

        navigation.open(Page.SHOP);

        verify(login).onHidden();
        verify(login, never()).onClosed();
    }

    /** The header button says Sign in, Account or Staff account, and opens the matching page. */
    @Test
    void accountButton_dependsOnRole() {
        assertEquals("Sign in", navigation.getAccountLabel());
        assertEquals(Page.LOGIN, navigation.getAccountPage());

        signInAs(Role.CUSTOMER);
        assertEquals("Account", navigation.getAccountLabel());
        assertEquals(Page.ACCOUNT, navigation.getAccountPage());

        navigation.logout();
        signInAs(Role.EMPLOYEE);
        assertEquals("Staff account", navigation.getAccountLabel());
    }
}
