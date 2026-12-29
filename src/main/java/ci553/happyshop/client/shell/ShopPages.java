package ci553.happyshop.client.shell;

import ci553.happyshop.account.AccountService;
import ci553.happyshop.account.PasswordHasher;
import ci553.happyshop.account.Session;
import ci553.happyshop.client.customer.AccountClient;
import ci553.happyshop.client.customer.AccountPage;
import ci553.happyshop.client.customer.AccountView;
import ci553.happyshop.client.customer.CustomerController;
import ci553.happyshop.client.customer.CustomerModel;
import ci553.happyshop.client.customer.CustomerView;
import ci553.happyshop.client.customer.RemoveProductNotifier;
import ci553.happyshop.client.login.LoginController;
import ci553.happyshop.client.login.LoginModel;
import ci553.happyshop.client.login.LoginView;
import ci553.happyshop.storageAccess.DatabaseRWCreator;
import ci553.happyshop.storageAccess.DerbyAccountRW;
import javafx.application.Platform;
import javafx.scene.Node;
import javafx.stage.Stage;

/**
 * Builds the shop, login and account pages.
 *
 * The shop, trolley and receipt are three parts of one customer client, and the account, orders and
 * wishlist are three pages of one account client. So those two are created once, here, and each page
 * shows a part of them. That is also why the trolley is still there when a guest signs in.
 */
public class ShopPages implements PageBuilder {
    final CustomerModel cusModel;
    final CustomerController cusController;

    private final Session session;
    private final CustomerView cusView;
    private final AccountView accountView;
    private NavigationModel navigationModel;

    /**
     * Creates the customer and account clients, linked in the same way as in Main.
     *
     * @param session who is signed in to the main window
     * @param window  the main window, which the stock shortage pop-up opens next to
     */
    public ShopPages(Session session, Stage window) {
        this.session = session;
        cusView = new CustomerView();
        cusController = new CustomerController();
        cusModel = new CustomerModel(DatabaseRWCreator.createDatabaseRW(), session);
        cusView.cusController = cusController;
        cusController.cusModel = cusModel;
        cusModel.cusView = cusView;
        cusView.useWindow(window);
        accountView = AccountClient.connect(cusView, cusController, cusModel, session);

        RemoveProductNotifier removeProductNotifier = new RemoveProductNotifier();
        removeProductNotifier.cusView = cusView;
        cusModel.removeProductNotifier = removeProductNotifier;
    }

    /**
     * Links events inside these pages to the main window's navigation. Separate from the constructor
     * because NavigationModel needs this builder first.
     *
     * @param navigationModel told when someone signs in
     * @param shellController opens the receipt and the shop, and logs out
     */
    public void connect(NavigationModel navigationModel, ShellController shellController) {
        this.navigationModel = navigationModel;
        cusView.onReceiptReady = () -> shellController.openPage(Page.RECEIPT);
        cusView.onReceiptClosed = () -> shellController.openPage(Page.SHOP);
        // Not CustomerController's "Log out", which would skip the check for an unfinished picker order
        accountView.accountController.onLogout = () -> shellController.chooseItem(SidebarItem.LOG_OUT);
    }

    /** {@inheritDoc} */
    @Override
    public ShellPage build(Page page) {
        return switch (page) {
            case LOGIN -> buildLogin();
            case SHOP -> new ShellPage() {
                @Override
                public Node getRoot() {
                    return cusView.getSearchPage();
                }

                // The user may have signed in, or changed their wishlist on its own page
                @Override
                public void onShown() {
                    cusView.getSearchPage(); // the layout must exist before its hearts are filled
                    cusController.refreshHearts();
                }
            };
            case TROLLEY -> cusView::getTrolleyPage; // ShellPage has one abstract method, so a method reference will do
            case RECEIPT -> cusView::getReceiptPage;
            case ACCOUNT -> buildAccountPage(AccountPage.ACCOUNT);
            case ORDERS -> buildAccountPage(AccountPage.ORDERS);
            case WISHLIST -> buildAccountPage(AccountPage.WISHLIST);
            default -> throw new IllegalArgumentException(page + " is not a shop page");
        };
    }

    /** Builds an account page. Its data is loaded every time it is shown, as staff may have moved an order on. */
    private ShellPage buildAccountPage(AccountPage accountPage) {
        return new ShellPage() {
            @Override
            public Node getRoot() {
                return accountView.getRoot();
            }

            @Override
            public void onShown() {
                accountView.accountController.loadPage(accountPage);
            }
        };
    }

    /** Builds a new login client, so nothing from an earlier user is left in it. */
    private ShellPage buildLogin() {
        AccountService accountService = new AccountService(
                new DerbyAccountRW(DatabaseRWCreator.dbURL), new PasswordHasher());
        LoginView loginView = new LoginView();
        LoginModel loginModel = new LoginModel(accountService, session, navigationModel::onSignedIn);
        LoginController loginController = new LoginController();
        loginView.loginController = loginController;
        loginController.loginModel = loginModel;
        loginModel.loginView = loginView;

        return new ShellPage() {
            @Override
            public Node getRoot() {
                return loginView.getRoot();
            }

            @Override
            public void onShown() {
                Platform.runLater(loginView::focusUsername); // later, once the page is in the window
            }

            // Leaving the page forgets the password, even if the user did not sign in
            @Override
            public void onHidden() {
                loginView.clear();
            }
        };
    }
}
