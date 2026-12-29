package ci553.happyshop.client.customer;

import ci553.happyshop.account.AccountStorageException;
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
 * The logic behind the wishlist hearts and the account window: the signed-in customer's
 * details, orders and wishlist. It uses no JavaFX, so tests replace the views with mocks.
 *
 * No method takes a username. It always comes from the Session, so a caller cannot ask for
 * another customer's data. Guests are refused with a NotSignedInException, which is checked,
 * so the compiler makes sure every caller asks them to sign in.
 */
public class AccountModel {
    public AccountView accountView; // the account window; part of MVC, wired like the other clients
    public CustomerView cusView;    // shows the hearts, and messages for guests
    public CustomerModel cusModel;  // owns the trolley

    private static final String USE_WISHLIST = "use your wishlist";
    private static final String UNAVAILABLE = "Your account is unavailable. Please try again later.";

    private final OrderHistoryReader orderHistory;
    private final WishlistRW wishlistRW;
    private final Session session;
    private AccountPage currentPage = null; // the page last opened; null before that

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

    // ----- What happens when the customer clicks something -----

    /**
     * Opens one of the account pages in the account window. A guest is asked to sign in instead.
     *
     * @param page the page to open
     */
    void openPage(AccountPage page) {
        if (loadPage(page)) {
            accountView.open();
        }
    }

    /**
     * Loads one of the account pages into the view without opening a window. The AppShell uses
     * this, because it shows the page inside the main window. A guest is asked to sign in instead.
     *
     * @param page the page to load
     * @return true if loaded; false if this is a guest
     */
    boolean loadPage(AccountPage page) {
        try {
            getUsername(); // refuses guests
        } catch (NotSignedInException e) {
            cusView.showMessage(e.getMessage());
            return false;
        }
        currentPage = page;
        refreshPage("");
        return true;
    }

    /** Reloads the open page, e.g. because staff may have changed the state of an order. */
    void refreshPage() {
        refreshPage("");
    }

    /**
     * Called when a heart in the search results is clicked. Adds or removes the product,
     * then updates the hearts and the wishlist page. A guest is asked to sign in.
     *
     * @param productId the product whose heart was clicked
     */
    void clickHeart(String productId) {
        try {
            toggleWishlist(productId);
            refreshHearts();
            refreshPage("");
        } catch (NotSignedInException e) {
            cusView.showMessage(e.getMessage());
        } catch (AccountStorageException e) {
            log(e);
            cusView.showMessage(UNAVAILABLE);
        }
    }

    /**
     * Called when Remove is clicked on the wishlist. Also empties the heart in the search results.
     *
     * @param productId the product to remove
     */
    void clickRemove(String productId) {
        try {
            removeFromWishlist(productId);
            refreshHearts();
            refreshPage("");
        } catch (NotSignedInException e) {
            refreshPage(e.getMessage());
        } catch (AccountStorageException e) {
            log(e);
            refreshPage(UNAVAILABLE);
        }
    }

    /**
     * Called when Add to trolley is clicked on the wishlist. The product stays in the wishlist.
     * It is read again first, because its price or stock may have changed since the page was opened.
     *
     * @param productId the product to add
     */
    void clickAddToTrolley(String productId) {
        try {
            Product latest = getWishlist().stream()
                    .filter(product -> product.getProductId().equals(productId))
                    .findFirst()
                    .orElse(null);
            if (latest == null) {
                refreshPage("That product is no longer in your wishlist.");
            } else if (cusModel.addToTrolley(latest)) {
                refreshPage(latest.getProductDescription() + " was added to your trolley.");
            } else {
                refreshPage(latest.getProductDescription() + " is out of stock.");
            }
        } catch (NotSignedInException e) {
            refreshPage(e.getMessage());
        } catch (AccountStorageException e) {
            log(e);
            refreshPage(UNAVAILABLE);
        }
    }

    /**
     * Fills the hearts of products in the wishlist. If wishlists cannot be read, every heart is
     * left empty, so that a problem with wishlists never stops the customer from searching.
     */
    void refreshHearts() {
        Set<String> productIds = Set.of();
        try {
            productIds = getWishlistProductIds();
        } catch (AccountStorageException e) {
            log(e);
        }
        cusView.updateHearts(productIds);
    }

    /**
     * Sends the current page's data to the account window. Does nothing if no page has been opened.
     *
     * @param message a message to show on the page; empty for none
     */
    private void refreshPage(String message) {
        if (currentPage == null || !session.isSignedIn()) {
            return;
        }
        String username = session.getAccount().getUsername();
        List<OrderSummary> orders = List.of();
        List<Product> wishlist = List.of();
        try {
            // Only read what this page shows
            if (currentPage.showsOrders()) {
                orders = orderHistory.findByCustomer(username);
            }
            if (currentPage.showsWishlist()) {
                wishlist = wishlistRW.findByUsername(username);
            }
        } catch (AccountStorageException e) {
            log(e);
            message = UNAVAILABLE;
        }
        accountView.update(currentPage, username, orders, wishlist, message);
    }

    /** Prints the cause of a storage problem for the developer; the customer sees a simpler message. */
    private void log(AccountStorageException e) {
        System.out.println(e.getMessage() + ": " + e.getCause());
    }

    // ----- The rules, with guests refused -----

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
