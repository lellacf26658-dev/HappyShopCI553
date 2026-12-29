package ci553.happyshop.client;

import ci553.happyshop.account.AccountService;
import ci553.happyshop.account.PasswordHasher;
import ci553.happyshop.account.Session;
import ci553.happyshop.client.customer.*;

import ci553.happyshop.client.emergency.EmergencyExit;
import ci553.happyshop.client.login.*;
import ci553.happyshop.client.orderDashboard.OrderDashboard;
import ci553.happyshop.client.picker.PickerController;
import ci553.happyshop.client.picker.PickerModel;
import ci553.happyshop.client.picker.PickerView;

import ci553.happyshop.client.warehouse.*;
import ci553.happyshop.orderManagement.OrderHub;
import ci553.happyshop.storageAccess.DatabaseRW;
import ci553.happyshop.storageAccess.DatabaseRWCreator;
import ci553.happyshop.storageAccess.DerbyAccountRW;
import ci553.happyshop.utility.UIStyle;
import javafx.application.Application;
import javafx.stage.Stage;

/**
 * The original multi-window application, now started by DemoLauncher. It opens each HappyShop
 * client (UI) in its own window, which shows the Observer pattern working across windows.
 * The normal application is the single window started by Launcher (see AppShell).
 *
 * It opens the login windows and EmergencyExit. After someone signs in, it opens the clients
 * for their role: Customer, or Picker, Order_Dashboard and Warehouse for an employee.
 *
 * It also performs essential setup tasks, such as initializing the
 * order map in OrderHub and registering observers.
 *
 * @version 1.5
 * @author  Shine Shan University of Brighton
 */

public class Main extends Application {
    private static final int TITLE_BAR_HEIGHT = 32; // space for a title bar when stacking staff windows

    // If your IDE shows 'public' as redundant (greyed out),
   // see the explanation in the Launcher class.
    public static void main(String[] args) {
        launch(args); // Launches the JavaFX application and calls the @Override start()
    }

    /**
     * Starts the system with two login windows. What opens next depends on who signs in:
     * the customer client for a CUSTOMER, or the staff clients for an EMPLOYEE.
     *
     * Having two windows simulates a multi-user environment, e.g. a customer and an employee
     * working at the same time on shared data. Each window has its own Session.
     */
    @Override
    public void start(Stage window) {
        startLoginClient();
        startLoginClient();

        // Loads the uncollected orders into the OrderHub. Staff clients opened later
        // are given these orders when they register.
        initializeOrderMap();

        startEmergencyExit();
    }

    /**
     * The login GUI - for signing in or creating a customer account.
     *
     * Creates one Session, shared by the login client and the clients opened from it.
     * The login window is hidden while the user is signed in and shown again after logging out.
     */
    private void startLoginClient(){
        Session session = new Session();
        AccountService accountService = new AccountService(
                new DerbyAccountRW(DatabaseRWCreator.dbURL), new PasswordHasher());

        LoginView loginView = new LoginView();
        RoleNavigator navigator = new RoleNavigator(session,
                () -> startCustomerClient(session, loginView),
                () -> startStaffClients(session, loginView));
        LoginModel loginModel = new LoginModel(accountService, session, navigator::openClients);
        LoginController loginController = new LoginController();

        loginView.loginController = loginController;
        loginController.loginModel = loginModel;
        loginModel.loginView = loginView;
        loginView.start(new Stage());
    }

    /** The customer GUI -search prodduct, add to trolley, cancel/submit trolley, view receipt.
     *
     * Responsible for setting up the MVC structure:
     * creates the Model, View, and Controller and links them together.
     *
     * It also creates the DatabaseRW instance via the DatabaseRWCreator
     * and passed into the CustomerModel using constructor injection.
     *
     * Once the components are linked, the customer interface (view) is started.
     *
     * Also creates the RemoveProductNotifier, which tracks the position of the Customer View
     * and is triggered by the Customer Model when products are short of stock at checkout.
     *
     * @param session   the signed-in customer, passed into the model by constructor injection
     * @param loginView the login window this client replaces until the customer logs out
     */
    private void startCustomerClient(Session session, LoginView loginView){

        DatabaseRW databaseRW = DatabaseRWCreator.createDatabaseRW();

        CustomerView cusView = new CustomerView();
        CustomerController cusController = new CustomerController();
        CustomerModel cusModel = new CustomerModel(databaseRW, session);

        cusView.cusController = cusController;
        cusController.cusModel = cusModel;
        cusModel.cusView = cusView;
        cusView.username = session.getAccount().getUsername();

        // The wishlist hearts and the account pages
        AccountView accountView = AccountClient.connect(cusView, cusController, cusModel, session);

        Stage window = new Stage();
        cusController.onLoggedOut = () -> {
            loginView.showAgain();
            accountView.close();
            window.close();
        };
        cusView.start(window);
        moveTo(window, loginView.getX(), loginView.getY());
        loginView.hide();

        // Pop-up used by the model to handle stock shortages at checkout
        RemoveProductNotifier removeProductNotifier = new RemoveProductNotifier();
        removeProductNotifier.cusView = cusView;
        cusModel.removeProductNotifier = removeProductNotifier;
    }

    /**
     * Opens all the staff clients for one employee, under a bar with a single "Log out" button.
     *
     * @param session   the signed-in employee
     * @param loginView the login window these clients replace until the employee logs out
     */
    private void startStaffClients(Session session, LoginView loginView){
        double x = loginView.getX();
        double y = loginView.getY();
        double clientsY = y + UIStyle.userBarHeight + TITLE_BAR_HEIGHT;
        double warehouseY = clientsY + UIStyle.pickerWinHeight + TITLE_BAR_HEIGHT;

        Stage pickerWindow = new Stage();
        PickerModel pickerModel = startPickerClient(pickerWindow);
        moveTo(pickerWindow, x, clientsY);

        Stage dashboardWindow = new Stage();
        OrderDashboard orderDashboard = startOrderDashboard(dashboardWindow);
        moveTo(dashboardWindow, x + UIStyle.pickerWinWidth + 10, clientsY);

        Stage warehouseWindow = new Stage();
        Runnable closeWarehousePopUps = startWarehouseClient(warehouseWindow);
        moveTo(warehouseWindow, x, warehouseY);

        // The new picker and dashboard joined after the orders were loaded, so send them now
        OrderHub.getOrderHub().notifyOrderDashboards();
        OrderHub.getOrderHub().notifyPickerModels();

        Stage barWindow = new Stage();
        StaffBar staffBar = new StaffBar();
        StaffLogoutModel staffLogoutModel = new StaffLogoutModel(session, pickerModel, () -> {
            loginView.showAgain();
            pickerModel.unregisterFromOrderHub();
            pickerWindow.close();
            orderDashboard.close();
            closeWarehousePopUps.run();
            warehouseWindow.close();
            barWindow.close();
        });
        staffBar.staffLogoutModel = staffLogoutModel;
        staffLogoutModel.staffBar = staffBar;
        staffBar.start(barWindow, session.getAccount().getUsername());
        moveTo(barWindow, x, y);
        loginView.hide();
    }

    /** Moves a window, replacing the position chosen for it by WinPosManager. */
    private void moveTo(Stage window, double x, double y){
        window.setX(x);
        window.setY(y);
    }

    /** The picker GUI, - for staff to pack customer's order,
     *
     * Creates the Model, View, and Controller objects for the Picker client.
     * Links them together so they can communicate with each other.
     * Starts the Picker interface.
     *
     * Also registers the PickerModel with the OrderHub to receive order notifications.
     *
     * @return the model, which is needed when the employee logs out
     */
    private PickerModel startPickerClient(Stage window){
        PickerModel pickerModel = new PickerModel();
        PickerView pickerView = new PickerView();
        PickerController pickerController = new PickerController();
        pickerView.pickerController = pickerController;
        pickerController.pickerModel = pickerModel;
        pickerModel.pickerView = pickerView;
        pickerModel.registerWithOrderHub();
        pickerView.start(window);
        return pickerModel;
    }

    //The OrderDashboard GUI - for customer to track their order's state(Ordered, Progressing, Collected)
    //This client is simple and does not follow the MVC pattern, as it only registers with the OrderHub
    //to receive order status notifications. All logic is handled internally within the OrderDashboard.
    private OrderDashboard startOrderDashboard(Stage window){
        OrderDashboard orderDashboard = new OrderDashboard();
        orderDashboard.start(window);
        orderDashboard.registerWithOrderHub();
        return orderDashboard;
    }

    //initialize the orderMap<orderId, orderState> for OrderHub during system startup
    private void initializeOrderMap(){
        OrderHub orderHub = OrderHub.getOrderHub();
        orderHub.initializeOrderMap();
    }


    /** The Warehouse GUI- for warehouse staff to manage stock;
     *
     * Initializes the Warehouse client's Model, View, and Controller,and links them together for communication.
     * It also creates the DatabaseRW instance via the DatabaseRWCreator and passed into the warehouse Model using constructor injection.
     * Once the components are linked, the warehouse interface (view) is started.
     *
     * Also creates the dependent HistoryWindow and AlertSimulator,
     * which track the position of the Warehouse window and are triggered by the Model when needed.
     * These components are linked after launching the Warehouse interface.
     *
     * @return an action that closes the two dependent windows, used when the employee logs out
     */
    private Runnable startWarehouseClient(Stage window){
        DatabaseRW databaseRW = DatabaseRWCreator.createDatabaseRW();
        WarehouseView view = new WarehouseView();
        WarehouseController controller = new WarehouseController();
        WarehouseModel model = new WarehouseModel(databaseRW);

        // Link controller, model, and view and start view
        view.controller = controller;
        controller.model = model;
        model.view = view;
        view.start(window);

        //create dependent views that need window info
        HistoryWindow historyWindow = new HistoryWindow();
        AlertSimulator alertSimulator = new AlertSimulator();

        // Link after start
        model.successHistoryWindow = historyWindow;
        model.alertSimulator = alertSimulator;
        historyWindow.warehouseView = view;
        alertSimulator.warehouseView = view;

        return () -> {
            historyWindow.closeHistoryWindow();
            alertSimulator.closeAlertSimulatorWindow();
        };
    }

    //starts the EmergencyExit GUI, - used to close the entire application immediatelly
    private void startEmergencyExit(){
        EmergencyExit.getEmergencyExit().showWindow();
    }
}



