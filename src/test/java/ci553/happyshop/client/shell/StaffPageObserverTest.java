package ci553.happyshop.client.shell;

import ci553.happyshop.account.Account;
import ci553.happyshop.account.Role;
import ci553.happyshop.account.Session;
import ci553.happyshop.client.orderDashboard.OrderDashboard;
import ci553.happyshop.client.picker.PickerModel;
import ci553.happyshop.client.picker.PickerView;
import ci553.happyshop.orderManagement.OrderHub;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Tests that staff pages observe the real {@link OrderHub} exactly once while they are open, and not
 * at all after logging out. The real NavigationModel, PickerPage and OrderDashboardPage are used.
 * Only the picker and dashboard are mocks, which count how often OrderHub notifies them.
 */
class StaffPageObserverTest {
    private final OrderHub orderHub = OrderHub.getOrderHub();
    private final Session session = new Session();
    private final List<PickerModel> pickers = new ArrayList<>();       // every picker created, in order
    private final List<OrderDashboard> dashboards = new ArrayList<>(); // every dashboard created
    private NavigationModel navigation;

    /** Signs an employee in and opens each staff page. */
    @BeforeEach
    void setUp() throws PageNotAllowedException {
        navigation = new NavigationModel(session, new FakePageBuilder(), this::buildStaffPage, () -> { });
        navigation.shellView = mock(ShellView.class);
        signInAndOpenStaffPages();
    }

    /** OrderHub is a singleton shared by every test, so leave nothing registered. */
    @AfterEach
    void tearDown() {
        pickers.forEach(orderHub::unregisterPickerModel);
        dashboards.forEach(orderHub::unregisterOrderDashboard);
    }

    private void signInAndOpenStaffPages() throws PageNotAllowedException {
        session.signIn(new Account("sam", "hash", "salt", Role.EMPLOYEE));
        navigation.open(Page.PICKER);
        navigation.open(Page.ORDER_DASHBOARD);
    }

    private ShellPage buildStaffPage(Page page) {
        if (page == Page.PICKER) {
            PickerModel picker = mock(PickerModel.class);
            doCallRealMethod().when(picker).registerWithOrderHub();
            doCallRealMethod().when(picker).unregisterFromOrderHub();
            pickers.add(picker);
            return new PickerPage(picker, mock(PickerView.class));
        }
        OrderDashboard dashboard = mock(OrderDashboard.class);
        doCallRealMethod().when(dashboard).registerWithOrderHub();
        doCallRealMethod().when(dashboard).close();
        dashboards.add(dashboard);
        return new OrderDashboardPage(dashboard);
    }

    /** Forgets earlier calls, then sends one update as OrderHub does when an order changes. */
    private void sendOneUpdate() {
        pickers.forEach(picker -> clearInvocations(picker));
        dashboards.forEach(dashboard -> clearInvocations(dashboard));
        orderHub.notifyPickerModels();
        orderHub.notifyOrderDashboards();
    }

    /** A new page is sent the current orders straight away, not only when the next one changes. */
    @Test
    void newPages_areSentCurrentOrders() {
        verify(pickers.get(0)).setOrderMap(any());
        verify(dashboards.get(0)).setOrderMap(any());
    }

    /** No duplicates: going back and forth between pages still gives one notification for each change. */
    @Test
    void reopenedPages_areNotifiedOnce() throws PageNotAllowedException {
        navigation.open(Page.SHOP);
        navigation.open(Page.PICKER);
        navigation.open(Page.ORDER_DASHBOARD);
        navigation.open(Page.PICKER);

        sendOneUpdate();

        assertEquals(1, pickers.size());
        assertEquals(1, dashboards.size());
        verify(pickers.get(0), times(1)).setOrderMap(any());
        verify(dashboards.get(0), times(1)).setOrderMap(any());
    }

    /** No leaks: after logging out, OrderHub no longer notifies the old pages. */
    @Test
    void afterLogout_pagesAreNotNotified() {
        navigation.logout();

        sendOneUpdate();

        verify(pickers.get(0), never()).setOrderMap(any());
        verify(dashboards.get(0), never()).setOrderMap(any());
    }

    /** After signing in again, only the new pages are notified. */
    @Test
    void afterSwitchingAccount_onlyNewPagesAreNotified() throws PageNotAllowedException {
        navigation.logout();
        signInAndOpenStaffPages();

        sendOneUpdate();

        verify(pickers.get(0), never()).setOrderMap(any());
        verify(pickers.get(1), times(1)).setOrderMap(any());
        verify(dashboards.get(0), never()).setOrderMap(any());
        verify(dashboards.get(1), times(1)).setOrderMap(any());
    }

    /** A picker part-way through an order cannot log out, and keeps being notified. */
    @Test
    void pickerWithOrder_blocksLogoutAndStaysRegistered() {
        when(pickers.get(0).hasOrderInProgress()).thenReturn(true);

        assertFalse(navigation.logout());
        sendOneUpdate();

        verify(navigation.shellView).showMessage("Complete the picker's order before logging out.");
        verify(pickers.get(0), times(1)).setOrderMap(any());
    }
}
