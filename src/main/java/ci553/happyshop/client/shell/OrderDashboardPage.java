package ci553.happyshop.client.shell;

import ci553.happyshop.client.orderDashboard.OrderDashboard;
import ci553.happyshop.orderManagement.OrderHub;
import javafx.scene.Node;

/** The order dashboard inside the main window. It observes OrderHub until it is closed. */
public class OrderDashboardPage implements ShellPage {
    private final OrderDashboard orderDashboard;

    /**
     * Registers the dashboard with OrderHub, once, for the same reason as PickerPage.
     *
     * @param orderDashboard the dashboard to show
     */
    public OrderDashboardPage(OrderDashboard orderDashboard) {
        this.orderDashboard = orderDashboard;
        orderDashboard.registerWithOrderHub();
        OrderHub.getOrderHub().notifyOrderDashboards(); // send the orders that were placed before now
    }

    /** {@inheritDoc} */
    @Override
    public Node getRoot() {
        return orderDashboard.getRoot();
    }

    /** {@inheritDoc} */
    @Override
    public void onClosed() {
        orderDashboard.close(); // also stops observing OrderHub
    }
}
