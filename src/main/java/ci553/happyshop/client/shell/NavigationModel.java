package ci553.happyshop.client.shell;

import ci553.happyshop.account.Role;
import ci553.happyshop.account.Session;

import java.util.EnumMap;
import java.util.Map;

/**
 * Decides which page the main window shows, and handles signing in and out.
 *
 * Each page is created the first time it is opened, then kept until the user logs out.
 * Keeping it means a picker does not lose the order they are working on by looking at another
 * page, and each staff page registers with OrderHub only once however often it is opened.
 */
public class NavigationModel {
    public ShellView shellView; // the main window; part of MVC, wired like the other clients

    private final Session session;
    private final PageBuilder shopPages;
    private final PageBuilder staffPages;
    private final Runnable clearShop;

    private final Map<Page, ShellPage> openedPages = new EnumMap<>(Page.class);
    private Page currentPage = null;               // null until the first page is opened
    private Page pageBeforeLogin = Page.SHOP;      // where to go back to after signing in

    /**
     * Dependency Injection via constructor.
     *
     * @param session    who is signed in to this window
     * @param shopPages  builds the shop, login and account pages
     * @param staffPages builds the staff pages
     * @param clearShop  empties the trolley and search when logging out, i.e. CustomerModel.logout()
     */
    public NavigationModel(Session session, PageBuilder shopPages, PageBuilder staffPages, Runnable clearShop) {
        this.session = session;
        this.shopPages = shopPages;
        this.staffPages = staffPages;
        this.clearShop = clearShop;
    }

    /**
     * Opens a page if the signed-in user's role allows it. If not, the current page stays open.
     *
     * The role is checked every time, even for a page that has been opened before, so it does
     * not matter whether the call came from a button or from other code.
     *
     * @param page the page to open
     * @throws PageNotAllowedException if this user may not open it
     */
    public void open(Page page) throws PageNotAllowedException {
        PageFactory factory = currentFactory();
        factory.checkAllowed(page);

        ShellPage shellPage = openedPages.get(page);
        if (shellPage == null) {
            shellPage = factory.openPage(page);
            openedPages.put(page, shellPage);
        }
        if (page == Page.LOGIN && currentPage != null && currentPage != Page.LOGIN) {
            pageBeforeLogin = currentPage;
        }
        if (page != currentPage) {
            hideCurrentPage();
        }
        currentPage = page;
        shellPage.onShown();
        shellView.showPage(page, shellPage);
    }

    /**
     * Returns true if the signed-in user may open the page. Used to decide which menu items to
     * show, so the menu always follows the same rules as open().
     *
     * @param page the page to check
     */
    public boolean isAllowed(Page page) {
        return currentFactory().allows(page);
    }

    /** Returns the page being shown, or null before the first one is opened. */
    public Page getCurrentPage() {
        return currentPage;
    }

    /**
     * Called after someone signs in. Returns them to the page they came from, with their
     * trolley kept, so a guest can fill a trolley and sign in just before checking out.
     */
    public void onSignedIn() {
        hideCurrentPage();
        close(Page.LOGIN); // so that nothing typed there is kept
        openOrShop(pageBeforeLogin);
        pageBeforeLogin = Page.SHOP;
    }

    /**
     * Logs the user out and returns to the shop as a guest. Every page is closed, so nothing
     * is left for the next user and no staff page keeps observing OrderHub.
     *
     * @return true if logged out; false if an open page refused, e.g. a picker has an unfinished order
     */
    public boolean logout() {
        String problem = getLogoutProblem();
        if (!problem.isEmpty()) {
            shellView.showMessage(problem);
            return false; // checked before anything is closed, so refusing changes nothing
        }
        hideCurrentPage();
        for (Page page : Page.values()) {
            close(page);
        }
        clearShop.run();
        session.signOut(); // CustomerModel.logout() does this too; repeated so it never depends on clearShop
        openOrShop(Page.SHOP);
        return true;
    }

    /** Returns why the user cannot log out yet, or an empty string if they can. Checks every open page. */
    public String getLogoutProblem() {
        for (ShellPage page : openedPages.values()) {
            String problem = page.getLogoutProblem();
            if (!problem.isEmpty()) {
                return problem;
            }
        }
        return "";
    }

    /** Returns the text of the header's right-hand button, which depends on who is signed in. */
    public String getAccountLabel() {
        if (!session.isSignedIn()) {
            return "Sign in";
        }
        return session.hasRole(Role.EMPLOYEE) ? "Staff account" : "Account";
    }

    /** Returns the page that button opens. */
    public Page getAccountPage() {
        return session.isSignedIn() ? Page.ACCOUNT : Page.LOGIN;
    }

    /** Tells the page being shown that it is about to be replaced. */
    private void hideCurrentPage() {
        ShellPage shellPage = openedPages.get(currentPage);
        if (shellPage != null) {
            shellPage.onHidden();
        }
        currentPage = null;
    }

    /** Throws a page away, if it has been opened. */
    private void close(Page page) {
        ShellPage shellPage = openedPages.remove(page);
        if (shellPage != null) {
            shellPage.onClosed();
        }
    }

    /** Opens a page, or the shop if that page is not allowed. */
    private void openOrShop(Page page) {
        try {
            open(isAllowed(page) ? page : Page.SHOP);
        } catch (PageNotAllowedException e) {
            throw new IllegalStateException("Every role must be able to open the shop", e);
        }
    }

    /** Works out the factory from the session each time, so it can never be out of date. */
    private PageFactory currentFactory() {
        return PageFactory.forSession(session, shopPages, staffPages);
    }
}
