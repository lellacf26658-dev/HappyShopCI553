package ci553.happyshop.client.customer;

import ci553.happyshop.account.Account;
import ci553.happyshop.account.NotSignedInException;
import ci553.happyshop.account.Role;
import ci553.happyshop.account.Session;
import ci553.happyshop.catalogue.OrderSummary;
import ci553.happyshop.catalogue.Product;
import ci553.happyshop.orderManagement.OrderState;
import ci553.happyshop.storageAccess.OrderHistoryReader;
import ci553.happyshop.storageAccess.WishlistRW;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.function.Executable;

import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeSet;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/** Tests the Account page's logic. No database, order files or JavaFX are needed. */
class AccountModelTest {
    private final Session session = new Session();
    private final OrderHistoryReader mockHistory = mock(OrderHistoryReader.class);
    private final FakeWishlistRW wishlistRW = new FakeWishlistRW();
    private AccountModel model;

    /** Remembers wishlists in a map, following the same rules as DerbyWishlistRW. */
    private static class FakeWishlistRW implements WishlistRW {
        private final Map<String, Set<String>> wishlists = new HashMap<>();

        private Set<String> idsFor(String username) {
            return wishlists.computeIfAbsent(username, name -> new TreeSet<>());
        }

        @Override
        public List<Product> findByUsername(String username) {
            List<Product> products = new ArrayList<>();
            idsFor(username).forEach(id -> products.add(new Product(id, "Product " + id, id + ".jpg", 10.00, 100)));
            return products;
        }

        @Override
        public boolean add(String username, String productId) {
            return idsFor(username).add(productId);
        }

        @Override
        public boolean remove(String username, String productId) {
            return idsFor(username).remove(productId);
        }
    }

    @BeforeEach
    void setUp() {
        model = new AccountModel(mockHistory, wishlistRW, session);
    }

    private void signInAs(String username) {
        session.signIn(new Account(username, "hash", "salt", Role.CUSTOMER));
    }

    /** The first click fills the heart. */
    @Test
    void toggle_newProduct_addsIt() throws NotSignedInException {
        signInAs("anna");

        assertTrue(model.toggleWishlist("0001"));

        assertEquals(Set.of("0001"), model.getWishlistProductIds());
        assertEquals("0001", model.getWishlist().get(0).getProductId());
    }

    /** The second click empties it again, leaving other products alone. */
    @Test
    void toggle_twice_removesOnlyThatProduct() throws NotSignedInException {
        signInAs("anna");
        model.toggleWishlist("0001");
        model.toggleWishlist("0002");

        assertFalse(model.toggleWishlist("0001"));

        assertEquals(Set.of("0002"), model.getWishlistProductIds());
    }

    /** Remove takes the product out, and pressing it again does not add it back. */
    @Test
    void remove_twice_staysRemoved() throws NotSignedInException {
        signInAs("anna");
        model.toggleWishlist("0001");

        model.removeFromWishlist("0001");
        model.removeFromWishlist("0001");

        assertTrue(model.getWishlist().isEmpty());
    }

    /** The next customer to use the window cannot see the last one's wishlist, which is still saved. */
    @Test
    void wishlist_followsTheSignedInCustomer() throws NotSignedInException {
        signInAs("anna");
        model.toggleWishlist("0001");
        session.signOut();

        signInAs("ben");
        assertTrue(model.getWishlist().isEmpty());
        assertTrue(model.getWishlistProductIds().isEmpty());
        session.signOut();

        signInAs("anna");
        assertEquals(Set.of("0001"), model.getWishlistProductIds());
    }

    /** Order history is only ever requested for the signed-in customer. */
    @Test
    void orders_areForTheSignedInCustomer() throws NotSignedInException {
        List<OrderSummary> annasOrders = List.of(
                new OrderSummary(1, LocalDateTime.now(), List.of(), 10.00, OrderState.ORDERED));
        when(mockHistory.findByCustomer("anna")).thenReturn(annasOrders);
        signInAs("anna");

        assertEquals(annasOrders, model.getOrders());
        assertEquals("anna", model.getUsername());
        verify(mockHistory).findByCustomer("anna");
        verifyNoMoreInteractions(mockHistory);
    }

    /** A guest is asked to sign in for everything on the page, and nothing is read or saved. */
    @Test
    void guest_isAskedToSignIn() {
        assertAsksToSignIn("Please sign in to use your wishlist.", () -> model.toggleWishlist("0001"));
        assertAsksToSignIn("Please sign in to use your wishlist.", () -> model.removeFromWishlist("0001"));
        assertAsksToSignIn("Please sign in to use your wishlist.", model::getWishlist);
        assertAsksToSignIn("Please sign in to see your orders.", model::getOrders);
        assertAsksToSignIn("Please sign in to see your account.", model::getUsername);

        assertTrue(wishlistRW.wishlists.isEmpty());
        verifyNoInteractions(mockHistory);
    }

    /** Guests can still search, so all their hearts are simply empty. */
    @Test
    void guest_hasNoFilledHearts() {
        assertTrue(model.getWishlistProductIds().isEmpty());
    }

    private void assertAsksToSignIn(String expectedMessage, Executable action) {
        assertEquals(expectedMessage, assertThrows(NotSignedInException.class, action).getMessage());
    }
}
