package ci553.happyshop.client.customer;

import ci553.happyshop.catalogue.Product;

public class CustomerController {
    public CustomerModel cusModel;
    public AccountModel accountModel; // the wishlist and account pages, set by AccountClient.connect()
    public Runnable onLoggedOut; // what to run after logging out, e.g. return to the login window

    public void doAction(String action) {
        switch (action) {
            case "Add to Trolley":
                cusModel.addToTrolley();
                break;
            case "Cancel":
                cusModel.cancel();
                break;
            case "Check Out":
                cusModel.checkOut();
                break;
            case "OK & Close":
                cusModel.closeReceipt();
                break;
            case "Log out":
                cusModel.logout();
                onLoggedOut.run();
                break;
        }
    }

    /**
     * Passes the customer's search text (a product ID or keyword) to the model.
     * The view supplies the text, so the model never reads UI controls directly.
     *
     * @param query the text typed in the search box
     */
    public void doSearch(String query) {
        accountModel.refreshHearts(); // the wishlist may have changed in another window
        cusModel.search(query);
    }

    /** Fills the right hearts again, e.g. because the shopper has just signed in. Used by the AppShell. */
    public void refreshHearts() {
        accountModel.refreshHearts();
    }

    /**
     * Called when the heart next to a search result is clicked.
     *
     * @param productId the product whose heart was clicked
     */
    public void clickHeart(String productId) {
        accountModel.clickHeart(productId);
    }

    /**
     * Opens an account page.
     *
     * @param page the page to open
     */
    public void openPage(AccountPage page) {
        accountModel.openPage(page);
    }

    /**
     * Tells the model which search result the customer has selected.
     *
     * @param product the product selected in the results list
     */
    public void selectProduct(Product product) {
        cusModel.selectProduct(product);
    }
}
