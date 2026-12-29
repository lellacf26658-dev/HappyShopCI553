package ci553.happyshop.client.customer;

import ci553.happyshop.account.NotSignedInException;
import ci553.happyshop.account.Session;
import ci553.happyshop.catalogue.OrderSummary;
import ci553.happyshop.catalogue.Product;
import ci553.happyshop.storageAccess.OrderHistoryReader;
import ci553.happyshop.storageAccess.WishlistRW;

import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

/**
 * The logic behind the Account page: the signed-in customer's details, orders and wishlist.
 *
 * No method takes a username. It always comes from the Session, so a caller cannot ask for
 * another customer's data. Guests are refused with a NotSignedInException, which is checked,
 * so the compiler makes sure every caller asks them to sign in.
 */
public class AccountModel {
    private static final String USE_WISHLIST = "use your wishlist";

    private final OrderHistoryReader orderHistory;
    private final WishlistRW wishlistRW;
    private final Session session;

    /**
     * Dependency Injection via constructor.
     *
     * @param orderHistory finds past orders
     * @param wishlistRW   saves wishlists
     * @param session      who is signed in to this customer window
     */
    public AccountModel(OrderHistoryReader orderHistory, WishlistRW wishlistRW, Session session) {
        this.orderHistory = orderHistory;
        this.wishlistRW = wishlistRW;
        this.session = session;
    }

    /**
     * Returns the signed-in customer's username.
     *
     * @throws NotSignedInException if this is a guest
     */
    String getUsername() throws NotSignedInException {
        return session.requireUsername("see your account");
    }

    /**
     * Returns the signed-in customer's orders, newest first.
     *
     * @throws NotSignedInException if this is a guest
     */
    List<OrderSummary> getOrders() throws NotSignedInException {
        return orderHistory.findByCustomer(session.requireUsername("see your orders"));
    }

    /**
     * Returns the products in the signed-in customer's wishlist.
     *
     * @throws NotSignedInException if this is a guest
     */
    List<Product> getWishlist() throws NotSignedInException {
        return wishlistRW.findByUsername(session.requireUsername(USE_WISHLIST));
    }

    /**
     * Returns the IDs of the products whose hearts should be filled.
     * A guest gets an empty set rather than an exception, because guests can still search.
     */
    Set<String> getWishlistProductIds() {
        if (!session.isSignedIn()) {
            return Set.of();
        }
        return wishlistRW.findByUsername(session.getAccount().getUsername()).stream()
                .map(Product::getProductId)
                .collect(Collectors.toSet());
    }

    /**
     * Called when a heart is clicked: adds the product, or removes it if it is already there.
     *
     * @param productId the product whose heart was clicked
     * @return true if the product is now in the wishlist, so the heart should be filled
     * @throws NotSignedInException if this is a guest
     */
    boolean toggleWishlist(String productId) throws NotSignedInException {
        String username = session.requireUsername(USE_WISHLIST);
        if (wishlistRW.remove(username, productId)) {
            return false;
        }
        wishlistRW.add(username, productId);
        return true;
    }

    /**
     * Removes a product from the wishlist. Does nothing if it is not there.
     *
     * @param productId the product to remove
     * @throws NotSignedInException if this is a guest
     */
    void removeFromWishlist(String productId) throws NotSignedInException {
        wishlistRW.remove(session.requireUsername(USE_WISHLIST), productId);
    }
}
