package ci553.happyshop.client.login;

import ci553.happyshop.account.Account;
import ci553.happyshop.account.AccountException;
import ci553.happyshop.account.AccountService;
import ci553.happyshop.account.AccountStorageException;
import ci553.happyshop.account.Session;

/**
 * Connects the login screen to the account rules, turning exceptions into messages.
 */
public class LoginModel {
    public LoginView loginView; // part of MVC, wired in the same way as the other clients

    private final AccountService accountService;
    private final Session session;
    private final Runnable onSignedIn;

    /**
     * @param accountService the sign-in and sign-up rules
     * @param session        where the signed-in account is stored
     * @param onSignedIn     what to run after signing in, e.g. open the right client
     */
    public LoginModel(AccountService accountService, Session session, Runnable onSignedIn) {
        this.accountService = accountService;
        this.session = session;
        this.onSignedIn = onSignedIn;
    }

    void signIn(String username, String password) {
        try {
            Account account = accountService.signIn(username, password);
            session.signIn(account);
            loginView.update("");
            onSignedIn.run();
        } catch (AccountException e) {
            loginView.update(e.getMessage());
        } catch (AccountStorageException e) {
            loginView.update("Accounts are unavailable. Please try again later.");
        }
    }

    void createAccount(String username, String password) {
        try {
            Account account = accountService.createAccount(username, password);
            session.signIn(account);
            loginView.update("");
            onSignedIn.run();
        } catch (AccountException e) {
            loginView.update(e.getMessage());
        } catch (AccountStorageException e) {
            loginView.update("Accounts are unavailable. Please try again later.");
        }
    }
}
