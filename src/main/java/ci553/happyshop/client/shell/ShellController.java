package ci553.happyshop.client.shell;

import ci553.happyshop.client.customer.CustomerController;

/**
 * Passes clicks in the header and sidebar to the right model. It uses no JavaFX, so every
 * action can be tested with a mock window.
 */
public class ShellController {
    public NavigationModel navigationModel;
    public SidebarModel sidebarModel;
    public ShellView shellView;
    public CustomerController cusController; // does the searching

    private final Runnable shutDown;

    /**
     * @param shutDown how to shut the application down, i.e. EmergencyExit.shutDown(). Passed in,
     *                 because calling it directly would also stop the tests.
     */
    public ShellController(Runnable shutDown) {
        this.shutDown = shutDown;
    }

    /**
     * Opens a page, or shows why this user may not open it. The sidebar closes either way, because
     * the page behind it can still be used from the keyboard.
     *
     * @param page the page to open
     */
    public void openPage(Page page) {
        if (sidebarModel.isOpen()) {
            closeSidebar();
        }
        try {
            navigationModel.open(page);
        } catch (PageNotAllowedException e) {
            shellView.showMessage(e.getMessage());
        }
    }

    /** Called when the right-hand button is clicked: Sign in for a guest, or their account. */
    public void openAccount() {
        openPage(navigationModel.getAccountPage());
    }

    /**
     * Called when the header's search is used, from any page. The results appear in the shop.
     *
     * @param query the text typed in the search box
     */
    public void search(String query) {
        openPage(Page.SHOP);
        cusController.doSearch(query);
    }

    /** Called when the menu button is clicked. */
    public void toggleSidebar() {
        sidebarModel.toggle();
        shellView.updateSidebar();
    }

    /** Called when Close, or anywhere outside the sidebar, is clicked. */
    public void closeSidebar() {
        sidebarModel.close();
        shellView.updateSidebar();
    }

    /**
     * Called when a sidebar item is chosen. The sidebar closes, then the item does its job.
     *
     * @param item the item chosen
     */
    public void chooseItem(SidebarItem item) {
        closeSidebar();
        switch (item) {
            case LOG_OUT -> navigationModel.logout();
            case SHUT_DOWN -> requestShutDown();
            default -> openPage(item.getPage());
        }
    }

    /**
     * Shuts down if the user confirms it. The window's X button uses this too, so there is only one
     * way out. Work such as a half-picked order does not block it, but the user is warned first.
     */
    public void requestShutDown() {
        String question = "Shut down HappyShop?";
        if (!navigationModel.getLogoutProblem().isEmpty()) {
            question += "\n\nAn order is still being picked and will be left unfinished.";
        }
        if (shellView.confirm(question, "Shut down")) {
            shutDown.run();
        }
    }
}
