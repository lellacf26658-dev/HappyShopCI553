package ci553.happyshop.client.login;

import ci553.happyshop.account.AccountService;
import ci553.happyshop.account.Session;

/**
 * Connects the login screen to the account rules, turning exceptions into messages.
 * SKELETON for the Red stage of TDD.
 */
public class LoginModel {
    public LoginView loginView; // part of MVC, wired in the same way as the other clients

    /**
     * @param accountService the sign-in and sign-up rules
     * @param session        where the signed-in account is stored
     * @param onSignedIn     what to run after signing in, e.g. open the right client
     */
    public LoginModel(AccountService accountService, Session session, Runnable onSignedIn) {
    }

    void signIn(String username, String password) {
        throw new UnsupportedOperationException("Not implemented yet");
    }

    void createAccount(String username, String password) {
        throw new UnsupportedOperationException("Not implemented yet");
    }
}
