package ci553.happyshop.client.customer;

import ci553.happyshop.catalogue.OrderSummary;
import ci553.happyshop.catalogue.Product;
import ci553.happyshop.utility.StorageLocation;
import ci553.happyshop.utility.UIStyle;
import ci553.happyshop.utility.WindowBounds;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Screen;
import javafx.stage.Stage;

import java.nio.file.Paths;
import java.util.List;

/**
 * The account pages, in a window of their own or inside the AppShell. It shows one of three pages (see AccountPage), built from two sections:
 * "Your orders" and "Your wishlist". The Account page shows both, with the username and Log out.
 *
 * It only displays what AccountModel sends and passes clicks to AccountController.
 */
public class AccountView {
    public AccountController accountController;
    public CustomerView cusView; // used to open this window near the customer window

    private static final int WIDTH = UIStyle.accountWinWidth;
    private static final int HEIGHT = UIStyle.accountWinHeight;

    // Column widths of the orders table. Items takes whatever space is left.
    private static final int ID_WIDTH = 80;
    private static final int DATE_WIDTH = 160;
    private static final int TOTAL_WIDTH = 90;
    private static final int STATUS_WIDTH = 100;

    private Stage window;    // only used when the account has its own window; created the first time it opens
    private ScrollPane root; // the layout, shown in that window or in the AppShell
    private Label laUsername;
    private Label laMessage;
    private HBox hbAccountHeading;
    private VBox vbOrdersSection;
    private VBox vbWishlistSection;
    private VBox vbOrders;   // the table inside "Your orders"
    private VBox vbWishlist; // the rows inside "Your wishlist"

    // What is on screen now. Rows are only rebuilt when these change, because rebuilding them as
    // the window comes to the front could replace a button while the customer is clicking it.
    private List<OrderSummary> shownOrders;
    private String shownWishlist;

    /** Returns the layout, creating it the first time. The AppShell shows it inside the main window. */
    public Parent getRoot() {
        if (root == null) {
            createRoot();
        }
        return root;
    }

    /**
     * Shows a page's data. The window itself is opened by open().
     *
     * @param page     which page to show
     * @param username the signed-in customer
     * @param orders   their orders, newest first
     * @param wishlist the products in their wishlist
     * @param message  a message for the customer; an empty message hides the box
     */
    public void update(AccountPage page, String username, List<OrderSummary> orders,
                       List<Product> wishlist, String message) {
        getRoot(); // makes sure the layout exists
        laUsername.setText("Username: " + username);
        laMessage.setText(message);
        setShown(laMessage, !message.isEmpty());
        setShown(hbAccountHeading, page == AccountPage.ACCOUNT);
        setShown(vbOrdersSection, page.showsOrders());
        setShown(vbWishlistSection, page.showsWishlist());

        if (!orders.equals(shownOrders)) {
            showOrders(orders);
            shownOrders = orders;
        }
        if (!wishlist.toString().equals(shownWishlist)) { // Product.toString() includes its price and stock
            showWishlist(wishlist);
            shownWishlist = wishlist.toString();
        }
    }

    /** Opens the window, or brings it to the front if it is already open. */
    public void open() {
        if (window == null) {
            createWindow();
        }
        if (!window.isShowing()) {
            // Slightly down and right of the customer window, but always fully on the screen
            WindowBounds customer = cusView.getWindowBounds();
            Rectangle2D screen = Screen.getPrimary().getVisualBounds();
            window.setX(Math.min(customer.x + 40, screen.getMaxX() - WIDTH));
            window.setY(Math.min(customer.y + 40, screen.getMaxY() - HEIGHT - 30)); // 30: the title bar
            window.show();
        }
        window.toFront();
    }

    /** Closes the window if it is open, e.g. when the customer logs out. */
    public void close() {
        if (window != null) {
            window.close();
        }
    }

    /** Creates the account's own window. */
    private void createWindow() {
        window = new Stage();
        window.setTitle("HappyShop Account");
        window.setScene(new Scene(getRoot(), WIDTH, HEIGHT));
        // Staff may have moved an order on while the customer was in another window
        window.focusedProperty().addListener((obs, wasFocused, isFocused) -> {
            if (isFocused) {
                accountController.refresh();
            }
        });
    }

    /** Builds the layout with empty sections, ready for update() to fill in. */
    private void createRoot() {
        Label laTitle = new Label("Your account");
        laTitle.setStyle(UIStyle.loginTitleStyle);
        laUsername = new Label();
        laUsername.setStyle(UIStyle.loginHintStyle);
        Button btnLogout = createButton("Log out", UIStyle.loginSecondaryBtnStyle);
        btnLogout.setOnAction(e -> accountController.logout());
        hbAccountHeading = new HBox(new VBox(2, laTitle, laUsername), createSpace(), btnLogout);
        hbAccountHeading.setAlignment(Pos.CENTER_LEFT);

        laMessage = new Label();
        laMessage.setStyle(UIStyle.loginMessageStyle);
        laMessage.setMaxWidth(Double.MAX_VALUE);

        vbOrders = new VBox();
        vbOrders.setStyle(UIStyle.accountTableStyle);
        vbOrdersSection = createSection("Your orders", vbOrders);
        vbWishlist = new VBox();
        vbWishlist.setStyle(UIStyle.accountTableStyle);
        vbWishlistSection = createSection("Your wishlist", vbWishlist);

        VBox page = new VBox(20, hbAccountHeading, laMessage, vbOrdersSection, vbWishlistSection);
        page.setPadding(new Insets(28));
        page.setStyle(UIStyle.accountPageStyle);
        root = new ScrollPane(page); // long order histories can be scrolled
        root.setFitToWidth(true);
        root.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        root.setStyle(UIStyle.accountScrollStyle);
    }

    /** Fills in the orders table: a heading row, then one row for each order. */
    private void showOrders(List<OrderSummary> orders) {
        vbOrders.getChildren().setAll(
                createOrderRow(UIStyle.accountHeaderRowStyle, "Order ID", "Date", "Items", "Total", "Status"));
        for (OrderSummary order : orders) {
            vbOrders.getChildren().add(createOrderRow(UIStyle.accountRowStyle,
                    String.valueOf(order.orderId()), order.dateText(), order.itemsText(),
                    String.format("£%.2f", order.total()), order.stateText()));
        }
        if (orders.isEmpty()) {
            vbOrders.getChildren().add(createEmptyRow("You have no orders yet."));
        }
    }

    /** Creates one row of the orders table. The heading row uses it too, so the columns line up. */
    private HBox createOrderRow(String style, String id, String date, String items, String total, String status) {
        Label laItems = new Label(items);
        laItems.setWrapText(true); // a long order uses more lines instead of being cut off
        laItems.setMinHeight(Region.USE_PREF_SIZE);
        laItems.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(laItems, Priority.ALWAYS);

        HBox row = new HBox(12, createColumn(id, ID_WIDTH), createColumn(date, DATE_WIDTH), laItems,
                createColumn(total, TOTAL_WIDTH), createColumn(status, STATUS_WIDTH));
        row.setStyle(style);
        return row;
    }

    /** Creates a fixed-width label for one column of the orders table. */
    private Label createColumn(String text, int width) {
        Label label = new Label(text);
        label.setMinWidth(width);
        label.setPrefWidth(width);
        return label;
    }

    /** Fills in the wishlist, with one row for each product. */
    private void showWishlist(List<Product> wishlist) {
        vbWishlist.getChildren().clear();
        for (Product product : wishlist) {
            vbWishlist.getChildren().add(createWishlistRow(product));
        }
        if (wishlist.isEmpty()) {
            vbWishlist.getChildren().add(
                    createEmptyRow("Your wishlist is empty. Click the heart next to a product to save it."));
        }
    }

    /** Creates a wishlist row: image, name, price, Remove and Add to trolley. */
    private HBox createWishlistRow(Product product) {
        String imageUri = Paths.get(StorageLocation.imageFolder + product.getProductImageName())
                .toAbsolutePath().toUri().toString();
        StackPane imageBox = new StackPane(new ImageView(new Image(imageUri, 44, 36, true, true)));
        imageBox.setMinSize(52, 40);
        imageBox.setPrefSize(52, 40);

        Label laName = new Label(product.getProductDescription());
        laName.setStyle(UIStyle.loginLabelStyle);
        Label laPrice = new Label(String.format("£%.2f", product.getUnitPrice()));
        laPrice.setMinWidth(Region.USE_PREF_SIZE);

        Button btnRemove = createButton("Remove", UIStyle.loginSecondaryBtnStyle);
        btnRemove.setOnAction(e -> accountController.removeFromWishlist(product.getProductId()));

        boolean inStock = product.getStockQuantity() > 0;
        Button btnAdd = createButton(inStock ? "Add to trolley" : "Out of stock", UIStyle.loginPrimaryBtnStyle);
        btnAdd.setPrefWidth(125); // the same width for both texts, so the rows line up
        btnAdd.setDisable(!inStock);
        btnAdd.setOnAction(e -> accountController.addToTrolley(product.getProductId()));

        HBox row = new HBox(12, imageBox, laName, createSpace(), laPrice, btnRemove, btnAdd);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setStyle(UIStyle.accountRowStyle);
        return row;
    }

    /** Puts a heading above a section's content. */
    private VBox createSection(String title, Node content) {
        Label laTitle = new Label(title);
        laTitle.setStyle(UIStyle.accountSectionTitleStyle);
        return new VBox(10, laTitle, content);
    }

    /** Creates the row shown when a section has nothing in it. */
    private HBox createEmptyRow(String text) {
        HBox row = new HBox(new Label(text));
        row.setStyle(UIStyle.accountRowStyle);
        return row;
    }

    /** Creates a button that never shrinks so much that its text is cut off. */
    private Button createButton(String text, String style) {
        Button button = new Button(text);
        button.setStyle(style);
        button.setMinWidth(Region.USE_PREF_SIZE);
        return button;
    }

    /** Creates an empty area that pushes whatever comes after it to the right. */
    private Region createSpace() {
        Region space = new Region();
        HBox.setHgrow(space, Priority.ALWAYS);
        return space;
    }

    /** Shows or hides part of the page. An unmanaged part takes up no space. */
    private void setShown(Node node, boolean shown) {
        node.setVisible(shown);
        node.setManaged(shown);
    }
}
