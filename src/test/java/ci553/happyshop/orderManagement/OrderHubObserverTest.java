package ci553.happyshop.orderManagement;

import ci553.happyshop.client.orderDashboard.OrderDashboard;
import ci553.happyshop.client.picker.PickerModel;
import org.junit.jupiter.api.Test;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

/** Tests that observers of {@link OrderHub} stop being notified once their employee logs out. */
class OrderHubObserverTest {
    private final OrderHub orderHub = OrderHub.getOrderHub();

    /** A picker is notified while registered, and not afterwards. */
    @Test
    void unregisteredPicker_isNoLongerNotified() {
        PickerModel picker = mock(PickerModel.class);
        orderHub.registerPickerModel(picker);
        orderHub.notifyPickerModels();

        orderHub.unregisterPickerModel(picker);
        orderHub.notifyPickerModels();

        verify(picker, times(1)).setOrderMap(any());
    }

    /** The same applies to an order dashboard. */
    @Test
    void unregisteredDashboard_isNoLongerNotified() {
        OrderDashboard dashboard = mock(OrderDashboard.class);
        orderHub.registerOrderDashboard(dashboard);
        orderHub.notifyOrderDashboards();

        orderHub.unregisterOrderDashboard(dashboard);
        orderHub.notifyOrderDashboards();

        verify(dashboard, times(1)).setOrderMap(any());
    }

    /** Registering twice by mistake still gives one notification for each change. */
    @Test
    void observersRegisteredTwice_areNotifiedOnce() {
        PickerModel picker = mock(PickerModel.class);
        OrderDashboard dashboard = mock(OrderDashboard.class);
        orderHub.registerPickerModel(picker);
        orderHub.registerPickerModel(picker);
        orderHub.registerOrderDashboard(dashboard);
        orderHub.registerOrderDashboard(dashboard);

        orderHub.notifyPickerModels();
        orderHub.notifyOrderDashboards();

        orderHub.unregisterPickerModel(picker); // OrderHub is shared by every test
        orderHub.unregisterOrderDashboard(dashboard);
        verify(picker, times(1)).setOrderMap(any());
        verify(dashboard, times(1)).setOrderMap(any());
    }
}
