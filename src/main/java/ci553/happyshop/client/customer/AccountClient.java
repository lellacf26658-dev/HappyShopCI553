package ci553.happyshop.client.customer;

import ci553.happyshop.account.AccountStorageException;
import ci553.happyshop.account.Session;
import ci553.happyshop.storageAccess.DatabaseRWCreator;
import ci553.happyshop.storageAccess.DerbyWishlistRW;
import ci553.happyshop.storageAccess.OrderHistoryReader;

/**
 * Creates the account window's Model, View and Controller and links them to a customer client.
 * Shared by Main and CustomerClient, so both are wired in the same way.
 */
public final class AccountClient {

    /** Not meant to be created: connect() is the only method. */
    private AccountClient() {
        throw new UnsupportedOperationException("AccountClient is a utility class");
    }

    /**
     * Adds the wishlist hearts and account pages to a customer client.
     *
     * @param cusView       the customer window
     * @param cusController its controller
     * @param cusModel      its model
     * @param session       who is signed in to the customer window
     * @return the account window, so that it can be closed when the customer logs out
     */
    public static AccountView connect(CustomerView cusView, CustomerController cusController,
                                      CustomerModel cusModel, Session session) {
        DerbyWishlistRW wishlistRW = new DerbyWishlistRW(DatabaseRWCreator.dbURL);
        try {
            wishlistRW.createTableIfMissing(); // for databases made before wishlists existed
        } catch (AccountStorageException e) {
            // Shopping still works without wishlists; AccountModel tells the customer if they use one
            System.out.println(e.getMessage() + ": " + e.getCause());
        }

        AccountModel accountModel = new AccountModel(new OrderHistoryReader(), wishlistRW, session);
        AccountController accountController = new AccountController();
        AccountView accountView = new AccountView();

        accountView.accountController = accountController;
        accountView.cusView = cusView;
        accountController.accountModel = accountModel;
        accountController.onLogout = () -> cusController.doAction("Log out"); // the same as in the customer window
        accountModel.accountView = accountView;
        accountModel.cusView = cusView;
        accountModel.cusModel = cusModel;
        cusController.accountModel = accountModel;
        return accountView;
    }
}
