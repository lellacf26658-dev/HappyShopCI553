package ci553.happyshop.client.shell;

import ci553.happyshop.client.orderDashboard.OrderDashboard;
import ci553.happyshop.client.picker.PickerController;
import ci553.happyshop.client.picker.PickerModel;
import ci553.happyshop.client.picker.PickerView;
import ci553.happyshop.client.warehouse.AlertSimulator;
import ci553.happyshop.client.warehouse.HistoryWindow;
import ci553.happyshop.client.warehouse.WarehouseController;
import ci553.happyshop.client.warehouse.WarehouseModel;
import ci553.happyshop.client.warehouse.WarehouseView;
import ci553.happyshop.storageAccess.DatabaseRWCreator;
import javafx.scene.Node;
import javafx.stage.Stage;

/**
 * Builds the staff pages. Each is the same Model, View and Controller that the DemoLauncher opens
 * in a separate window. Only EmployeePageFactory is given this builder.
 */
public class StaffPages implements PageBuilder {
    private final Stage window;

    /**
     * @param window the main window, which the warehouse's pop-ups open next to
     */
    public StaffPages(Stage window) {
        this.window = window;
    }

    /** {@inheritDoc} */
    @Override
    public ShellPage build(Page page) {
        return switch (page) {
            case WAREHOUSE -> buildWarehouse();
            case PICKER -> buildPicker();
            case ORDER_DASHBOARD -> new OrderDashboardPage(new OrderDashboard());
            default -> throw new IllegalArgumentException(page + " is not a staff page");
        };
    }

    private ShellPage buildPicker() {
        PickerModel pickerModel = new PickerModel();
        PickerView pickerView = new PickerView();
        PickerController pickerController = new PickerController();
        pickerView.pickerController = pickerController;
        pickerController.pickerModel = pickerModel;
        pickerModel.pickerView = pickerView;
        return new PickerPage(pickerModel, pickerView);
    }

    private ShellPage buildWarehouse() {
        WarehouseView view = new WarehouseView();
        WarehouseController controller = new WarehouseController();
        WarehouseModel model = new WarehouseModel(DatabaseRWCreator.createDatabaseRW());
        view.controller = controller;
        controller.model = model;
        model.view = view;
        view.useWindow(window);

        HistoryWindow historyWindow = new HistoryWindow();
        AlertSimulator alertSimulator = new AlertSimulator();
        model.successHistoryWindow = historyWindow;
        model.alertSimulator = alertSimulator;
        historyWindow.warehouseView = view;
        alertSimulator.warehouseView = view;

        return new ShellPage() {
            @Override
            public Node getRoot() {
                return view.getRoot();
            }

            // The pop-ups stay in front of the main window, so do not leave them over another page
            @Override
            public void onHidden() {
                historyWindow.closeHistoryWindow();
                alertSimulator.closeAlertSimulatorWindow();
            }
        };
    }
}
