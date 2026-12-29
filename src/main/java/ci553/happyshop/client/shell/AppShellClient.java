package ci553.happyshop.client.shell;

import ci553.happyshop.account.Session;
import ci553.happyshop.client.emergency.EmergencyExit;
import ci553.happyshop.orderManagement.OrderHub;
import javafx.application.Application;
import javafx.stage.Stage;

/**
 * Starts HappyShop as one window, like a real online shop. This is what Launcher runs.
 * It creates the shell's Model, View and Controller, links them, and opens the shop as a guest.
 */
public class AppShellClient extends Application {

    @Override
    public void start(Stage window) {
        Session session = new Session(); // nobody is signed in yet, so the user starts as a guest

        // The two page builders. PageFactory decides which roles get to use them.
        ShopPages shopPages = new ShopPages(session, window);
        StaffPages staffPages = new StaffPages(window);

        // Models
        NavigationModel navigationModel =
                new NavigationModel(session, shopPages, staffPages, shopPages.cusModel::logout);
        SidebarModel sidebarModel = new SidebarModel(session, navigationModel::isAllowed);

        // View and controller. The singleton's shutdown is reused, but its window is never shown here.
        AppShell appShell = new AppShell();
        ShellController shellController = new ShellController(EmergencyExit.getEmergencyExit()::shutDown);

        // Link them
        appShell.shellController = shellController;
        appShell.navigationModel = navigationModel;
        appShell.sidebarModel = sidebarModel;
        navigationModel.shellView = appShell;
        shellController.navigationModel = navigationModel;
        shellController.sidebarModel = sidebarModel;
        shellController.shellView = appShell;
        shellController.cusController = shopPages.cusController;
        shopPages.connect(navigationModel, shellController);
        shopPages.cusModel.onUpdated = () -> appShell.updateBasketCount(shopPages.cusModel.getItemCount());

        // Loads the uncollected orders. Staff pages are sent them when they are opened.
        OrderHub.getOrderHub().initializeOrderMap();

        appShell.start(window);
        shellController.openPage(Page.SHOP);
    }
}
