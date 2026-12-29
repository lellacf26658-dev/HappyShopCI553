package ci553.happyshop.client.shell;

import ci553.happyshop.client.customer.CustomerController;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/** Tests {@link ShellController}. The window, navigation and shutdown are mocks, so nothing really closes. */
class ShellControllerTest {
    private final NavigationModel mockNavigation = mock(NavigationModel.class);
    private final ShellView mockShell = mock(ShellView.class);
    private final Runnable mockShutDown = mock(Runnable.class);
    private final SidebarModel sidebar = new SidebarModel(null, page -> true);
    private final ShellController controller = new ShellController(mockShutDown);

    @BeforeEach
    void setUp() {
        controller.navigationModel = mockNavigation;
        controller.sidebarModel = sidebar;
        controller.shellView = mockShell;
        controller.cusController = mock(CustomerController.class);
        when(mockNavigation.getLogoutProblem()).thenReturn("");
    }

    /** A refused page gives a message instead of a crash. */
    @Test
    void refusedPage_showsMessage() throws PageNotAllowedException {
        doThrow(new PageNotAllowedException("Not allowed.")).when(mockNavigation).open(Page.PICKER);

        controller.openPage(Page.PICKER);

        verify(mockShell).showMessage("Not allowed.");
    }

    /** Searching from any page opens the shop, where the results are shown. */
    @Test
    void search_opensShopAndSearches() throws PageNotAllowedException {
        controller.search("TV");

        InOrder order = inOrder(mockNavigation, controller.cusController);
        order.verify(mockNavigation).open(Page.SHOP);
        order.verify(controller.cusController).doSearch("TV");
    }

    /** The menu button opens the sidebar, and clicking outside it closes it. */
    @Test
    void sidebar_opensAndCloses() {
        controller.toggleSidebar();
        assertTrue(sidebar.isOpen());

        controller.closeSidebar();
        assertFalse(sidebar.isOpen());
        verify(mockShell, times(2)).updateSidebar();
    }

    /** Choosing a page in the sidebar opens it and closes the sidebar. */
    @Test
    void choosingPage_opensItAndClosesSidebar() throws PageNotAllowedException {
        controller.toggleSidebar();

        controller.chooseItem(SidebarItem.ORDERS);

        assertFalse(sidebar.isOpen());
        verify(mockNavigation).open(Page.ORDERS);
    }

    /** The sidebar also closes if a page is opened some other way, e.g. from the header by keyboard. */
    @Test
    void openingPageElsewhere_closesSidebar() {
        controller.toggleSidebar();

        controller.openPage(Page.TROLLEY);

        assertFalse(sidebar.isOpen());
    }

    /** Log out goes through NavigationModel, which checks for unfinished work. */
    @Test
    void choosingLogOut_logsOut() {
        controller.chooseItem(SidebarItem.LOG_OUT);

        verify(mockNavigation).logout();
    }

    /** Shut down does nothing until the user confirms it. */
    @Test
    void shutDown_whenCancelled_doesNothing() {
        when(mockShell.confirm(anyString(), anyString())).thenReturn(false);

        controller.chooseItem(SidebarItem.SHUT_DOWN);

        verify(mockShell).confirm("Shut down HappyShop?", "Shut down");
        verifyNoInteractions(mockShutDown);
    }

    /** Once confirmed, the shared shutdown is run once. The window's X button calls the same method. */
    @Test
    void shutDown_whenConfirmed_shutsDownOnce() {
        when(mockShell.confirm(anyString(), anyString())).thenReturn(true);

        controller.requestShutDown();

        verify(mockShutDown).run();
    }

    /** An employee is warned if a picker's order is unfinished. */
    @Test
    void shutDown_withUnfinishedOrder_warnsFirst() {
        when(mockNavigation.getLogoutProblem()).thenReturn("Complete the picker's order before logging out.");

        controller.requestShutDown();

        verify(mockShell).confirm(contains("left unfinished"), eq("Shut down"));
    }
}
