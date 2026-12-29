package ci553.happyshop.client.login;

import ci553.happyshop.account.Account;
import ci553.happyshop.account.AccountException;
import ci553.happyshop.account.AccountService;
import ci553.happyshop.account.AccountStorageException;
import ci553.happyshop.account.Session;

/**
 * The model of the login client. Passes what the user typed to AccountService, then either
 * starts the session or shows why it was refused. It uses no JavaFX, so tests need no window.
 */
public class LoginModel {
    public LoginView loginView; // part of MVC, wired in the same way as the other clients

    private final AccountService accountService;
    private final Session session;
    private final Runnable onSignedIn;

    /**
     * An action that gives an account or is refused: signing in or signing up.
     * Java's own Supplier cannot be used because it does not allow checked exceptions.
     */
    @FunctionalInterface
    private interface AccountAction {
        Account run() throws AccountException;
    }

    /**
     * Dependency Injection via constructor.
     *
     * @param accountService signs users in and creates accounts
     * @param session        where the signed-in account is stored
     * @param onSignedIn     what to run after signing in, e.g. open the right client
     */
    public LoginModel(AccountService accountService, Session session, Runnable onSignedIn) {
        this.accountService = accountService;
        this.session = session;
        this.onSignedIn = onSignedIn;
    }

    /**
     * Signs in to an existing account, or shows why that was refused.
     *
     * @param username the username as typed
     * @param password the password as typed
     */
    void signIn(String username, String password) {
        startSession(() -> accountService.signIn(username, password));
    }

    /**
     * Creates a customer account and signs in to it, or shows why that was refused.
     *
     * @param username the username as typed
     * @param password the password as typed
     */
    void createAccount(String username, String password) {
        startSession(() -> accountService.createAccount(username, password));
    }

    /**
     * Runs the action. If it gives an account, starts the session and moves on to the next window;
     * otherwise shows a message and leaves the session unchanged.
     *
     * @param action signing in or signing up
     */
    private void startSession(AccountAction action) {
        Account account;
        try {
            account = action.run();
        } catch (AccountException e) { // the user can fix this, so tell them what is wrong
            loginView.update(e.getMessage());
            return;
        } catch (AccountStorageException e) { // the user cannot fix this, so do not blame their details
            System.out.println(e.getMessage() + ": " + e.getCause());
            loginView.update("Accounts are unavailable. Please try again later.");
            return;
        }
        session.signIn(account);
        loginView.update(""); // clear any earlier message
        onSignedIn.run();
    }
}
