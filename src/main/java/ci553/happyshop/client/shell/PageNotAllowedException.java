package ci553.happyshop.client.shell;

import ci553.happyshop.account.AccountException;

/**
 * Thrown when a user tries to open a page that their role does not allow.
 * Checked, like the other account problems, so callers cannot forget to handle a refusal.
 */
public class PageNotAllowedException extends AccountException {
    public PageNotAllowedException(String message) {
        super(message);
    }
}
