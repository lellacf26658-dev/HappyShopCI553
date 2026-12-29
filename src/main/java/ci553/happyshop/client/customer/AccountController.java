package ci553.happyshop.client.customer;

/** Passes the customer's actions in the account window to the models. */
public class AccountController {
    public AccountModel accountModel;
    public CustomerController cusController; // logging out is the same action as in the customer window

    /** Called when the account window comes to the front, so its details are up to date. */
    void refresh() {
        accountModel.refreshPage();
    }

    /** Called when Remove is clicked next to a wishlist product. */
    void removeFromWishlist(String productId) {
        accountModel.clickRemove(productId);
    }

    /** Called when Add to trolley is clicked next to a wishlist product. */
    void addToTrolley(String productId) {
        accountModel.clickAddToTrolley(productId);
    }

    /** Called when Log out is clicked. */
    void logout() {
        cusController.doAction("Log out");
    }
}
