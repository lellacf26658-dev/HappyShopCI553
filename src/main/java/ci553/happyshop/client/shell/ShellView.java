package ci553.happyshop.client.shell;

/**
 * What NavigationModel needs from the main window. It is an interface so that the
 * model does not depend on JavaFX, and tests can use a mock.
 */
public interface ShellView {

    /**
     * Swaps the centre of the window to another page. The header and sidebar should also be
     * refreshed, because who is signed in may have changed.
     *
     * @param page      which page it is
     * @param shellPage the page to show
     */
    void showPage(Page page, ShellPage shellPage);

    /**
     * Shows a message, e.g. why the user cannot log out yet.
     *
     * @param message the message to show
     */
    void showMessage(String message);
}
