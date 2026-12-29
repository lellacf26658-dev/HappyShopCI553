package ci553.happyshop.client.customer;

import ci553.happyshop.account.Account;
import ci553.happyshop.account.AccountStorageException;
import ci553.happyshop.account.Role;
import ci553.happyshop.account.Session;
import ci553.happyshop.catalogue.OrderSummary;
import ci553.happyshop.catalogue.Product;
import ci553.happyshop.orderManagement.OrderState;
import ci553.happyshop.storageAccess.OrderHistoryReader;
import ci553.happyshop.storageAccess.WishlistRW;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.InOrder;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Set;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/**
 * Tests what {@link AccountModel} tells the views when the customer clicks something.
 * The views, storage and customer model are Mockito mocks, so no window is opened.
 */
class AccountPagesTest {
    private static final String UNAVAILABLE = "Your account is unavailable. Please try again later.";
    private static final Product TV = new Product("0001", "TV", "0001.jpg", 269.00, 100);
    private static final List<OrderSummary> ORDERS = List.of(
            new OrderSummary(1, LocalDateTime.of(2026, 12, 18, 9, 30), List.of(), 269.00, OrderState.ORDERED));

    private final Session session = new Session();
    private final OrderHistoryReader mockHistory = mock(OrderHistoryReader.class);
    private final WishlistRW mockWishlist = mock(WishlistRW.class);
    private final AccountView mockAccountView = mock(AccountView.class);
    private final CustomerView mockCusView = mock(CustomerView.class);
    private final CustomerModel mockCusModel = mock(CustomerModel.class);
    private AccountModel model;

    /** Signs Anna in. She has one order and a TV in her wishlist. */
    @BeforeEach
    void setUp() {
        session.signIn(new Account("anna", "hash", "salt", Role.CUSTOMER));
        when(mockHistory.findByCustomer("anna")).thenReturn(ORDERS);
        when(mockWishlist.findByUsername("anna")).thenReturn(List.of(TV));
        model = new AccountModel(mockHistory, mockWishlist, session);
        model.accountView = mockAccountView;
        model.cusView = mockCusView;
        model.cusModel = mockCusModel;
    }

    private void breakWishlistStorage() {
        when(mockWishlist.findByUsername(any())).thenThrow(new AccountStorageException("Database down", null));
        when(mockWishlist.remove(any(), any())).thenThrow(new AccountStorageException("Database down", null));
    }

    /** The Account page has everything, and is filled in before it is opened. */
    @Test
    void accountPage_showsOrdersAndWishlist() {
        model.openPage(AccountPage.ACCOUNT);

        InOrder order = inOrder(mockAccountView);
        order.verify(mockAccountView).update(AccountPage.ACCOUNT, "anna", ORDERS, List.of(TV), "");
        order.verify(mockAccountView).open();
    }

    /** The Orders page has only orders. */
    @Test
    void ordersPage_showsOnlyOrders() {
        model.openPage(AccountPage.ORDERS);

        verify(mockAccountView).update(AccountPage.ORDERS, "anna", ORDERS, List.of(), "");
    }

    /** The Wishlist page has only the wishlist. */
    @Test
    void wishlistPage_showsOnlyWishlist() {
        model.openPage(AccountPage.WISHLIST);

        verify(mockAccountView).update(AccountPage.WISHLIST, "anna", List.of(), List.of(TV), "");
    }

    /** A guest is asked to sign in, and the window does not open. */
    @Test
    void guest_openingPage_isAskedToSignIn() {
        session.signOut();

        model.openPage(AccountPage.ACCOUNT);

        verify(mockCusView).showMessage("Please sign in to see your account.");
        verifyNoInteractions(mockAccountView);
    }

    /** A guest clicking a heart is asked to sign in, and nothing is saved. */
    @Test
    void guest_clickingHeart_isAskedToSignIn() {
        session.signOut();

        model.clickHeart("0001");

        verify(mockCusView).showMessage("Please sign in to use your wishlist.");
        verify(mockCusView, never()).updateHearts(any());
        verifyNoInteractions(mockWishlist);
    }

    /** Clicking a heart redraws the hearts, and does not open the account window by itself. */
    @Test
    void clickHeart_updatesHearts() {
        model.clickHeart("0001");

        verify(mockWishlist).add("anna", "0001");
        verify(mockCusView).updateHearts(Set.of("0001"));
        verifyNoInteractions(mockAccountView);
    }

    /** If the wishlist page is already open, clicking a heart updates it too. */
    @Test
    void clickHeart_withPageOpen_updatesPage() {
        model.openPage(AccountPage.WISHLIST);

        model.clickHeart("0001");

        verify(mockAccountView, times(2)).update(AccountPage.WISHLIST, "anna", List.of(), List.of(TV), "");
    }

    /** Remove updates the page and empties the heart in the search results. */
    @Test
    void clickRemove_updatesPageAndHearts() {
        model.openPage(AccountPage.WISHLIST);
        when(mockWishlist.findByUsername("anna")).thenReturn(List.of());

        model.clickRemove("0001");

        verify(mockWishlist).remove("anna", "0001");
        verify(mockCusView).updateHearts(Set.of());
        verify(mockAccountView).update(AccountPage.WISHLIST, "anna", List.of(), List.of(), "");
    }

    /** Add to trolley confirms what was added and keeps the product in the wishlist. */
    @Test
    void clickAddToTrolley_inStock_confirms() {
        when(mockCusModel.addToTrolley(TV)).thenReturn(true);
        model.openPage(AccountPage.WISHLIST);

        model.clickAddToTrolley("0001");

        verify(mockCusModel).addToTrolley(TV);
        verify(mockWishlist, never()).remove(any(), any());
        verify(mockAccountView).update(AccountPage.WISHLIST, "anna", List.of(), List.of(TV),
                "TV was added to your trolley.");
    }

    /** A product that sold out while the page was open is refused, using its latest stock. */
    @Test
    void clickAddToTrolley_soldOutSincePageOpened_isRefused() {
        model.openPage(AccountPage.WISHLIST);
        Product soldOutTv = new Product("0001", "TV", "0001.jpg", 269.00, 0);
        when(mockWishlist.findByUsername("anna")).thenReturn(List.of(soldOutTv));

        model.clickAddToTrolley("0001");

        verify(mockCusModel).addToTrolley(soldOutTv);
        verify(mockAccountView).update(AccountPage.WISHLIST, "anna", List.of(), List.of(soldOutTv),
                "TV is out of stock.");
    }

    /** A product deleted by the warehouse while the page was open is explained. */
    @Test
    void clickAddToTrolley_productGone_isExplained() {
        model.openPage(AccountPage.WISHLIST);
        when(mockWishlist.findByUsername("anna")).thenReturn(List.of());

        model.clickAddToTrolley("0001");

        verifyNoInteractions(mockCusModel);
        verify(mockAccountView).update(AccountPage.WISHLIST, "anna", List.of(), List.of(),
                "That product is no longer in your wishlist.");
    }

    /** Refreshing an open page picks up a new order state. */
    @Test
    void refreshPage_showsNewOrderState() {
        model.openPage(AccountPage.ORDERS);
        List<OrderSummary> collected = List.of(new OrderSummary(1, LocalDateTime.of(2026, 12, 18, 9, 30),
                List.of(), 269.00, OrderState.COLLECTED));
        when(mockHistory.findByCustomer("anna")).thenReturn(collected);

        model.refreshPage();

        verify(mockAccountView).update(AccountPage.ORDERS, "anna", collected, List.of(), "");
    }

    /** If wishlists cannot be read, the page says so but still shows the orders. */
    @Test
    void storageFailure_openingPage_showsMessageAndOrders() {
        breakWishlistStorage();

        model.openPage(AccountPage.ACCOUNT);

        verify(mockAccountView).update(AccountPage.ACCOUNT, "anna", ORDERS, List.of(), UNAVAILABLE);
    }

    /** A failed heart click is explained, and searching still works with empty hearts. */
    @Test
    void storageFailure_heartsAreExplainedOrEmpty() {
        breakWishlistStorage();

        model.clickHeart("0001");
        verify(mockCusView).showMessage(UNAVAILABLE);

        model.refreshHearts();
        verify(mockCusView).updateHearts(Set.of());
    }

    /** Inside the main window the page is filled in, but no separate account window opens. */
    @Test
    void loadPage_updatesViewWithoutOpeningWindow() {
        assertTrue(model.loadPage(AccountPage.ORDERS));

        verify(mockAccountView).update(AccountPage.ORDERS, "anna", ORDERS, List.of(), "");
        verify(mockAccountView, never()).open();
    }

    /** A guest is refused there too. */
    @Test
    void loadPage_asGuest_isRefused() {
        session.signOut();

        assertFalse(model.loadPage(AccountPage.ORDERS));

        verifyNoInteractions(mockAccountView);
    }
}
