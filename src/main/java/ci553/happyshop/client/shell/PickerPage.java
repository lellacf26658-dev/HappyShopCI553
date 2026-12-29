package ci553.happyshop.client.shell;

import ci553.happyshop.client.picker.PickerModel;
import ci553.happyshop.client.picker.PickerView;
import ci553.happyshop.orderManagement.OrderHub;
import javafx.scene.Node;

/** The picker inside the main window. It observes OrderHub from when it is created until it is closed. */
public class PickerPage implements ShellPage {
    private final PickerModel pickerModel;
    private final PickerView pickerView;

    /**
     * Registers the picker with OrderHub. NavigationModel creates a page only once until logout,
     * so this does not happen again each time the page is opened.
     *
     * @param pickerModel the picker's model, already linked to its view
     * @param pickerView  the picker's view
     */
    public PickerPage(PickerModel pickerModel, PickerView pickerView) {
        this.pickerModel = pickerModel;
        this.pickerView = pickerView;
        pickerView.getRoot(); // the layout must exist before any orders arrive
        pickerModel.registerWithOrderHub();
        OrderHub.getOrderHub().notifyPickerModels(); // send the orders that were placed before now
    }

    /** {@inheritDoc} */
    @Override
    public Node getRoot() {
        return pickerView.getRoot();
    }

    /** {@inheritDoc} */
    @Override
    public void onClosed() {
        pickerModel.unregisterFromOrderHub();
    }

    /** An order is locked to its picker, so if they left, nobody could finish it. */
    @Override
    public String getLogoutProblem() {
        return pickerModel.hasOrderInProgress() ? "Complete the picker's order before logging out." : "";
    }
}
