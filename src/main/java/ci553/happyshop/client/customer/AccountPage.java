package ci553.happyshop.client.customer;

/** The pages the account window can show, and which sections each one includes. */
public enum AccountPage {
    ACCOUNT(true, true),   // everything: username, orders, wishlist and Log out
    ORDERS(true, false),
    WISHLIST(false, true);

    private final boolean showsOrders;
    private final boolean showsWishlist;

    AccountPage(boolean showsOrders, boolean showsWishlist) {
        this.showsOrders = showsOrders;
        this.showsWishlist = showsWishlist;
    }

    /** Returns true if the page includes "Your orders". */
    public boolean showsOrders() { return showsOrders; }

    /** Returns true if the page includes "Your wishlist". */
    public boolean showsWishlist() { return showsWishlist; }
}
