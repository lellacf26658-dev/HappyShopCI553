package ci553.happyshop.client.picker;

import ci553.happyshop.utility.UIStyle;
import ci553.happyshop.utility.WinPosManager;
import javafx.event.ActionEvent;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 * The Order Picker window is for staff to prepare customer's order.
 * It contains two root views:
 * 1. vbOrderMapRoot - the default view, displaying available orders awaiting assignment.
 * 2. vbOrderDetailRoot - displayed once this picker is assigned an order, allowing them to view
 *    and prepare the order.
 *
 * The window initially shows the orderMapRoot.
 * Once an order is assigned to this picker,the view switches to orderDetailRoot.
 * The view switches to orderMapRoot for the next task after the order is prepared and collected by customer.
 */

public class PickerView  {
    public PickerController pickerController;

    private final int WIDTH = UIStyle.pickerWinWidth;
    private final int HEIGHT = UIStyle.pickerWinHeight;

    private StackPane root; // holds whichever of the two layouts below is showing
    private VBox vbOrderMapRoot;
    private VBox vbOrderDetailRoot;

    //Three UI controls need updating when program going on
    private TextArea taOrderMap = new TextArea();
          // TextArea for displaying a list of orders and their states(orderId → state)
    private TextArea taOrderDetail = new TextArea();
        // TextArea for displaying detailed information about an order after it is assigned to this picker.
    private Label laOrderDetailRootTitle;
       // Label used as the title for the Order Detail root.
       // Reminds the picker not to close the window if the order hasn't been collected by the customer.

    /** Returns the picker's layout, creating it the first time. The AppShell shows it as a page. */
    public Parent getRoot() {
        if (root == null) {
            vbOrderMapRoot = createOrderMapRoot();
            vbOrderDetailRoot = createOrderDetailRoot();
            root = new StackPane(vbOrderMapRoot);
        }
        return root;
    }

    /**
     * Shows the picker in a window of its own.
     *
     * @param window the window to use
     */
    public void start(Stage window) {
        window.setScene(new Scene(getRoot(), WIDTH, HEIGHT));
        window.setTitle("🛒 HappyShop Order Picker");
        WinPosManager.registerWindow(window,WIDTH,HEIGHT); //calculate position x and y for this window
        window.show();

        // Set the window close request to prevent closing if the order is not collected
        window.setOnCloseRequest(event -> {
            if (!taOrderDetail.getText().equals("")) {
                event.consume(); // Prevent window from closing
                laOrderDetailRootTitle.setText("Pls complete the order before closing.");
            }
        });
    }

    private VBox createOrderMapRoot() {
        Label laOrderMapRootTitle = new Label("Orders Waiting for Processing");
        laOrderMapRootTitle.setStyle(UIStyle.labelTitleStyle);

        taOrderMap.setEditable(false);
        taOrderMap.setPrefSize(WIDTH, HEIGHT - 100);
        taOrderMap.setStyle(UIStyle.textFieldStyle);

        Button btnPickNextOrder = new Button("Pick Next Order");
        btnPickNextOrder.setOnAction(this::buttonClicked);
        btnPickNextOrder.setStyle(UIStyle.buttonStyle);

        VBox vbOrdersListRoot = new VBox(15, laOrderMapRootTitle, taOrderMap, btnPickNextOrder);
        vbOrdersListRoot.setAlignment(Pos.TOP_CENTER);
        vbOrdersListRoot.setStyle(UIStyle.rootStyleYellow);

        return vbOrdersListRoot;
    }

    private VBox createOrderDetailRoot() {
        laOrderDetailRootTitle = new Label("Progressing Order Details");
        laOrderDetailRootTitle.setStyle(UIStyle.labelTitleStyle);

        taOrderDetail.setEditable(false);
        taOrderDetail.setPrefSize(WIDTH, HEIGHT - 100);
        taOrderDetail.setStyle(UIStyle.textFieldStyle);

        Button btnCollected = new Button("Customer Collected");
        btnCollected.setOnAction(this::buttonClicked);
        btnCollected.setStyle(UIStyle.buttonStyle);

        VBox vbOrderDetailsRoot = new VBox(15, laOrderDetailRootTitle, taOrderDetail, btnCollected);
        vbOrderDetailsRoot.setAlignment(Pos.TOP_CENTER);
        vbOrderDetailsRoot.setStyle(UIStyle.rootStyleBlue);

        return vbOrderDetailsRoot;
    }


    private void buttonClicked(ActionEvent event) {
        Button button = (Button) event.getSource();
        String btnText = button.getText();
        // Based on the button's text, performs the appropriate action and switches the displayed root.
        switch (btnText) {
            case "Pick Next Order":
                root.getChildren().setAll(vbOrderDetailRoot); // switch to OrderDetailRoot
                pickerController.doPickNextOrder();
                break;
            case "Customer Collected":
                pickerController.doCollected();
                root.getChildren().setAll(vbOrderMapRoot); // switch back to orderMapRoot
                break;
        }
    }

    void update(String orderMapText, String orderDetailText) {
        taOrderMap.setText(orderMapText);
        taOrderDetail.setText(orderDetailText);
        laOrderDetailRootTitle.setText("Progressing Order Details");
    }
}
