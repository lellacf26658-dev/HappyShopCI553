package ci553.happyshop.client.shell;

/**
 * Every item that can appear in the sidebar, in the order it is shown.
 * Items that open a page name it, so whether they show depends on who may open that page.
 */
public enum SidebarItem {
    SIGN_IN(Section.MAIN, "Sign in", Page.LOGIN),
    ACCOUNT(Section.MAIN, "Account", Page.ACCOUNT),
    ORDERS(Section.MAIN, "Your orders", Page.ORDERS),
    WISHLIST(Section.MAIN, "Wishlist", Page.WISHLIST),
    WAREHOUSE(Section.STAFF, "Warehouse", Page.WAREHOUSE),
    PICKER(Section.STAFF, "Picker", Page.PICKER),
    ORDER_DASHBOARD(Section.STAFF, "Order Dashboard", Page.ORDER_DASHBOARD),
    LOG_OUT(Section.LOG_OUT, "Log out", null),
    SHUT_DOWN(Section.BOTTOM, "Shut down", null);

    /** The groups the sidebar is divided into, from top to bottom. */
    public enum Section { MAIN, STAFF, LOG_OUT, BOTTOM }

    private final Section section;
    private final String label;
    private final Page page;

    SidebarItem(Section section, String label, Page page) {
        this.section = section;
        this.label = label;
        this.page = page;
    }

    public Section getSection() { return section; }

    /** Returns the text to show. */
    public String getLabel() { return label; }

    /** Returns the page this item opens, or null if it does something else (log out or shut down). */
    public Page getPage() { return page; }
}
