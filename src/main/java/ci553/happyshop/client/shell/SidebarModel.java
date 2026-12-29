package ci553.happyshop.client.shell;

import ci553.happyshop.account.Session;

import java.util.Arrays;
import java.util.List;
import java.util.function.Predicate;

/**
 * Remembers whether the sidebar is open, and decides which items it shows.
 * It uses no JavaFX: the view draws what this model says.
 */
public class SidebarModel {
    private final Session session;
    private final Predicate<Page> isAllowed;
    private boolean open = false;

    /**
     * @param session   who is signed in
     * @param isAllowed whether the user may open a page, i.e. NavigationModel.isAllowed(). Sharing that
     *                  rule means the sidebar can never offer a page that would then be refused.
     */
    public SidebarModel(Session session, Predicate<Page> isAllowed) {
        this.session = session;
        this.isAllowed = isAllowed;
    }

    /** Opens the sidebar if it is closed, or closes it if it is open. Used by the menu button. */
    public void toggle() {
        open = !open;
    }

    /** Closes the sidebar, e.g. when the user clicks outside it or chooses an item. */
    public void close() {
        open = false;
    }

    /** Returns true if the sidebar is open. */
    public boolean isOpen() {
        return open;
    }

    /**
     * Returns the items to show in one section, from top to bottom.
     * An empty list means the section, including its heading, should not be shown.
     *
     * @param section the section of the sidebar
     */
    public List<SidebarItem> getItems(SidebarItem.Section section) {
        return Arrays.stream(SidebarItem.values())
                .filter(item -> item.getSection() == section)
                .filter(this::isShown)
                .toList();
    }

    /** Page items follow the role rules, Log out needs someone signed in, and Shut down always shows. */
    private boolean isShown(SidebarItem item) {
        if (item.getPage() != null) {
            return isAllowed.test(item.getPage());
        }
        return item != SidebarItem.LOG_OUT || session.isSignedIn();
    }
}
