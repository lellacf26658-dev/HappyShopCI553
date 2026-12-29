package ci553.happyshop.client.shell;

import ci553.happyshop.account.Session;

import java.util.Set;

/**
 * Factory Method pattern: this is the Creator, and ShellPage is the product.
 *
 * openPage() has the steps that are the same for every role: check the page is allowed, then
 * create it. The factory method, createPage(), is overridden by one subclass for each role.
 * Supporting a new role means adding a subclass, not editing this class (Open/Closed Principle).
 *
 * This is where role-based access is enforced. Hiding a button only makes the window tidier.
 */
public abstract class PageFactory {
    private final Set<Page> allowedPages;

    /**
     * @param allowedPages every page this role may open
     */
    protected PageFactory(Set<Page> allowedPages) {
        this.allowedPages = Set.copyOf(allowedPages);
    }

    /**
     * Chooses the factory for whoever is signed in.
     *
     * @param session    who is signed in
     * @param shopPages  builds the pages customers and guests use
     * @param staffPages builds the staff pages; only passed on if the user is an employee
     * @return the factory for their role, or the guest factory if nobody is signed in
     */
    public static PageFactory forSession(Session session, PageBuilder shopPages, PageBuilder staffPages) {
        if (!session.isSignedIn()) {
            return new GuestPageFactory(shopPages);
        }
        // With no default case, adding a new Role will not compile until its pages are decided here
        return switch (session.getAccount().getRole()) {
            case CUSTOMER -> new CustomerPageFactory(shopPages);
            case EMPLOYEE -> new EmployeePageFactory(shopPages, staffPages);
        };
    }

    /**
     * Returns true if this role may open the page.
     *
     * @param page the page to check
     */
    public final boolean allows(Page page) {
        return allowedPages.contains(page);
    }

    /**
     * Refuses a page this role may not open. Final, so no subclass can weaken the check.
     *
     * @param page the page to check
     * @throws PageNotAllowedException if this role may not open it
     */
    public final void checkAllowed(Page page) throws PageNotAllowedException {
        if (!allows(page)) {
            throw new PageNotAllowedException(refusalMessage());
        }
    }

    /**
     * Checks that a page is allowed, then creates it.
     *
     * @param page the page to open
     * @return the new page
     * @throws PageNotAllowedException if this role may not open it; nothing is created
     */
    public final ShellPage openPage(Page page) throws PageNotAllowedException {
        checkAllowed(page);
        return createPage(page);
    }

    /**
     * The factory method: creates a page for this role. Only called for allowed pages.
     *
     * @param page the page to create
     * @return the new page
     */
    protected abstract ShellPage createPage(Page page);

    /** Returns what to tell this role's users when a page is refused. */
    protected abstract String refusalMessage();
}
