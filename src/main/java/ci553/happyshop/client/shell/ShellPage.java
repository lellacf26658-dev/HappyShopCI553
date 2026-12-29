package ci553.happyshop.client.shell;

import javafx.scene.Node;

/**
 * One page of the main window. Each client stays its own MVC unit; this is the small part
 * the main window needs to know about it.
 */
public interface ShellPage {

    /** Returns the page's layout, ready to be placed in the centre of the main window. */
    Node getRoot();

    /** Called every time the page is shown, so it can reload anything that may have changed. */
    default void onShown() { }

    /** Called every time the user moves to another page, and before onClosed(), e.g. to close pop-ups. */
    default void onHidden() { }

    /**
     * Called once when the page is thrown away, which happens when the user logs out.
     * Staff pages stop observing OrderHub here, so OrderHub never keeps updating a page nobody can see.
     */
    default void onClosed() { }

    /**
     * Returns why the user cannot log out yet, or an empty string if they can.
     * For example, a picker must finish an order they have already started.
     */
    default String getLogoutProblem() { return ""; }
}
