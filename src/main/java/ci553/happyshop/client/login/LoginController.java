package ci553.happyshop.client.login;

/** Passes the user's actions from LoginView to LoginModel. */
public class LoginController {
    public LoginModel loginModel;

    /** Called when the user presses "Sign in" or Enter. */
    public void doSignIn(String username, String password) {
        loginModel.signIn(username, password);
    }

    /** Called when the user presses "Create account". */
    public void doCreateAccount(String username, String password) {
        loginModel.createAccount(username, password);
    }
}
