package ci553.happyshop.client.shell;

import ci553.happyshop.utility.UIStyle;
import javafx.animation.TranslateTransition;
import javafx.geometry.Pos;
import javafx.geometry.Rectangle2D;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.control.Tooltip;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.SVGPath;
import javafx.stage.Screen;
import javafx.stage.Stage;
import javafx.util.Duration;

import java.util.List;

/**
 * The main window: a header, a sidebar menu, and a centre area showing one page at a time.
 *
 * This is the View of the shell's own MVC unit. It asks NavigationModel and SidebarModel what to
 * draw and passes every click to ShellController. It knows nothing about the pages except that
 * each one is a ShellPage, so adding a page does not change this class.
 */
public class AppShell implements ShellView {
    public ShellController shellController;
    public NavigationModel navigationModel; // only read, for the text of the account button
    public SidebarModel sidebarModel;       // only read, for whether it is open and what it holds

    private static final Duration SLIDE_TIME = Duration.millis(200);
    private static final String MENU_SHAPE = "M0 0 H16 V2 H0 Z M0 6 H16 V8 H0 Z M0 12 H16 V14 H0 Z";
    private static final String BASKET_SHAPE = "M0 6 H4 L7 0 H9 L6.5 6 H11.5 L9 0 H11 L14 6 H18 V8 H17 L15 16 H3 L1 8 H0 Z";

    private Stage window;

    // Header
    private Button btnMenu;
    private SVGPath menuIcon;
    private TextField tfSearch;
    private Label laBasketCount;
    private Button btnAccount;

    // Below the header
    private Label laMessage;       // a strip across the top of the page, hidden when there is nothing to say
    private StackPane pageArea;    // holds the current page
    private Region shade;          // dims the page while the sidebar is open, and stops it being clicked
    private VBox sidebar;
    private TranslateTransition slide;

    /**
     * Builds and shows the main window. A page must then be opened, or the centre stays empty.
     *
     * @param window the window to use
     */
    public void start(Stage window) {
        this.window = window;
        BorderPane root = new BorderPane();
        root.setTop(createHeader()); // added first, so the Tab key visits the header before the page
        root.setCenter(createBody());
        // A filter sees every click before the control that was clicked, so clicking anywhere outside
        // the sidebar closes it, including on the header. The menu button is left to toggle it.
        root.addEventFilter(MouseEvent.MOUSE_PRESSED, e -> {
            if (sidebarModel.isOpen() && !isInside(e, sidebar) && !isInside(e, btnMenu)) {
                shellController.closeSidebar();
            }
        });

        Rectangle2D screen = Screen.getPrimary().getVisualBounds();
        window.setScene(new Scene(root,
                Math.min(UIStyle.shellWinWidth, screen.getWidth()),
                Math.min(UIStyle.shellWinHeight, screen.getHeight() - 30))); // 30: the title bar
        window.setMinWidth(UIStyle.shellWinMinWidth);
        window.setMinHeight(UIStyle.shellWinMinHeight);
        window.setTitle("HappyShop");
        window.setOnCloseRequest(e -> {
            e.consume(); // the controller decides, exactly as for "Shut down" in the sidebar
            shellController.requestShutDown();
        });
        window.show();
        tfSearch.requestFocus();
    }

    // ----- Header -----

    /** Builds the header: menu, shop name, search, wishlist, basket and account. */
    private HBox createHeader() {
        menuIcon = createIcon(MENU_SHAPE);
        btnMenu = createIconButton(menuIcon, "Menu");
        btnMenu.setOnAction(e -> shellController.toggleSidebar());

        Label laShop = new Label("HappyShop");
        laShop.setStyle(UIStyle.shellShopNameStyle);
        laShop.setMinWidth(Region.USE_PREF_SIZE);

        tfSearch = new TextField();
        tfSearch.setPromptText("Search products...");
        tfSearch.setStyle(UIStyle.loginFieldStyle);
        tfSearch.setOnAction(e -> shellController.search(tfSearch.getText())); // pressing Enter also searches
        HBox.setHgrow(tfSearch, Priority.ALWAYS);
        Button btnSearch = createTextButton("Search");
        btnSearch.setOnAction(e -> shellController.search(tfSearch.getText()));

        Button btnWishlist = createIconButton(createIcon(UIStyle.heartShape), "Wishlist");
        btnWishlist.setOnAction(e -> shellController.openPage(Page.WISHLIST));

        laBasketCount = new Label();
        laBasketCount.setStyle(UIStyle.shellBadgeStyle);
        laBasketCount.setMinWidth(Region.USE_PREF_SIZE);
        HBox hbBasket = new HBox(6, createIcon(BASKET_SHAPE), laBasketCount);
        hbBasket.setAlignment(Pos.CENTER);
        Button btnBasket = createIconButton(hbBasket, "Trolley");
        btnBasket.setOnAction(e -> shellController.openPage(Page.TROLLEY));
        updateBasketCount(0);

        btnAccount = createTextButton("Sign in");
        btnAccount.setOnAction(e -> shellController.openAccount());

        HBox header = new HBox(12, btnMenu, laShop, tfSearch, btnSearch, btnWishlist, btnBasket, btnAccount);
        header.setAlignment(Pos.CENTER_LEFT);
        header.setStyle(UIStyle.shellHeaderStyle);
        return header;
    }

    /** Draws an icon from an outline, because fonts show symbols such as a basket differently. */
    private SVGPath createIcon(String shape) {
        SVGPath icon = new SVGPath();
        icon.setContent(shape);
        icon.setFill(Color.web(UIStyle.shellDarkColour));
        return icon;
    }

    /** Creates a header button that shows an icon. The name is read by screen readers and the tooltip. */
    private Button createIconButton(Node icon, String name) {
        Button button = new Button();
        button.setGraphic(icon);
        button.setStyle(UIStyle.loginSecondaryBtnStyle);
        button.setMinWidth(Region.USE_PREF_SIZE);
        button.setTooltip(new Tooltip(name));
        button.setAccessibleText(name);
        return button;
    }

    /** Creates an outlined button that never shrinks so much that its text is cut off. */
    private Button createTextButton(String text) {
        Button button = new Button(text);
        button.setStyle(UIStyle.loginSecondaryBtnStyle);
        button.setMinWidth(Region.USE_PREF_SIZE);
        return button;
    }

    /**
     * Shows how many items are in the trolley.
     *
     * @param count the number of items
     */
    public void updateBasketCount(int count) {
        laBasketCount.setText(String.valueOf(count));
    }

    // ----- The page and its message -----

    /** Builds everything below the header. The sidebar is on top of the page, so it slides over it. */
    private StackPane createBody() {
        laMessage = new Label();
        laMessage.setStyle(UIStyle.loginMessageStyle);
        laMessage.setMaxWidth(Double.MAX_VALUE);
        laMessage.setWrapText(true);
        hideMessage();
        pageArea = new StackPane();
        pageArea.setAlignment(Pos.TOP_CENTER);
        pageArea.setMinHeight(0); // a tall page shrinks to fit instead of pushing the window's edge down
        VBox.setVgrow(pageArea, Priority.ALWAYS);
        VBox page = new VBox(laMessage, pageArea);
        page.setStyle(UIStyle.accountPageStyle);

        shade = new Region();
        shade.setStyle(UIStyle.shellShadeStyle);
        shade.setVisible(false);

        sidebar = new VBox(8);
        sidebar.setStyle(UIStyle.shellSidebarStyle);
        sidebar.setMinWidth(UIStyle.shellSidebarWidth);
        sidebar.setMaxWidth(UIStyle.shellSidebarWidth);
        sidebar.setTranslateX(-UIStyle.shellSidebarWidth); // starts just off the left edge
        sidebar.setVisible(false); // so that its buttons cannot be reached with the Tab key
        slide = new TranslateTransition(SLIDE_TIME, sidebar);
        slide.setOnFinished(e -> sidebar.setVisible(sidebarModel.isOpen()));

        StackPane body = new StackPane(page, shade, sidebar);
        StackPane.setAlignment(sidebar, Pos.CENTER_LEFT);
        Rectangle edges = new Rectangle(); // cuts off the part of the sidebar that has slid out
        edges.widthProperty().bind(body.widthProperty());
        edges.heightProperty().bind(body.heightProperty());
        body.setClip(edges);
        return body;
    }

    /** {@inheritDoc} */
    @Override
    public void showPage(Page page, ShellPage shellPage) {
        hideMessage(); // it was about the previous page
        pageArea.getChildren().setAll(shellPage.getRoot());
        String accountLabel = navigationModel.getAccountLabel();
        boolean justLoggedOut = accountLabel.equals("Sign in") && !btnAccount.getText().equals(accountLabel);
        if (justLoggedOut) {
            tfSearch.clear(); // so the next user does not see what was searched for
        }
        btnAccount.setText(accountLabel);
        updateSidebar();
    }

    /** {@inheritDoc} */
    @Override
    public void showMessage(String message) {
        laMessage.setText(message);
        laMessage.setVisible(true);
        laMessage.setManaged(true);
    }

    /** Hides the message strip. An unmanaged label takes up no space. */
    private void hideMessage() {
        laMessage.setVisible(false);
        laMessage.setManaged(false);
    }

    /** {@inheritDoc} */
    @Override
    public boolean confirm(String question, String confirmText) {
        ButtonType confirm = new ButtonType(confirmText, ButtonBar.ButtonData.OK_DONE);
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION, question, confirm, ButtonType.CANCEL);
        alert.initOwner(window);
        alert.setTitle("HappyShop");
        alert.setHeaderText(null);
        return alert.showAndWait().orElse(ButtonType.CANCEL) == confirm;
    }

    // ----- Sidebar -----

    /** {@inheritDoc} */
    @Override
    public void updateSidebar() {
        boolean open = sidebarModel.isOpen();
        fillSidebar();
        shade.setVisible(open);
        btnMenu.setStyle(open ? UIStyle.loginPrimaryBtnStyle : UIStyle.loginSecondaryBtnStyle);
        menuIcon.setFill(open ? Color.WHITE : Color.web(UIStyle.shellDarkColour));

        slide.stop(); // in case it is still moving the other way
        if (open) {
            sidebar.setVisible(true);
        }
        slide.setToX(open ? 0 : -UIStyle.shellSidebarWidth);
        slide.play();
    }

    /** Builds the menu from what the model says this user may see. */
    private void fillSidebar() {
        Label laTitle = new Label("Menu");
        laTitle.setStyle(UIStyle.accountSectionTitleStyle);
        Button btnClose = createTextButton("Close");
        btnClose.setOnAction(e -> shellController.closeSidebar());
        Region gap = new Region();
        HBox.setHgrow(gap, Priority.ALWAYS); // pushes Close to the right
        HBox heading = new HBox(laTitle, gap, btnClose);
        heading.setAlignment(Pos.CENTER_LEFT);
        sidebar.getChildren().setAll(heading);

        addSection(SidebarItem.Section.MAIN, "");
        addSection(SidebarItem.Section.STAFF, "Staff");
        addSection(SidebarItem.Section.LOG_OUT, "");

        Region space = new Region();
        VBox.setVgrow(space, Priority.ALWAYS); // pushes Shut down to the bottom
        sidebar.getChildren().add(space);
        for (SidebarItem item : sidebarModel.getItems(SidebarItem.Section.BOTTOM)) {
            sidebar.getChildren().add(createItem(item, UIStyle.shellQuietItemStyle));
        }
    }

    /**
     * Adds a dividing line, an optional heading and the section's items.
     * A section with no items is left out completely, so customers do not see an empty "Staff" heading.
     */
    private void addSection(SidebarItem.Section section, String heading) {
        List<SidebarItem> items = sidebarModel.getItems(section);
        if (items.isEmpty()) {
            return;
        }
        Region line = new Region();
        line.setStyle(UIStyle.shellDividerStyle);
        line.setMinHeight(1);
        sidebar.getChildren().add(line);
        if (!heading.isEmpty()) {
            Label laHeading = new Label(heading);
            laHeading.setStyle(UIStyle.loginLabelStyle);
            sidebar.getChildren().add(laHeading);
        }
        for (SidebarItem item : items) {
            Button button = createItem(item, UIStyle.shellItemStyle);
            button.setMaxWidth(Double.MAX_VALUE); // as wide as the sidebar
            sidebar.getChildren().add(button);
        }
    }

    /** Creates the button for one item. */
    private Button createItem(SidebarItem item, String style) {
        Button button = new Button(item.getLabel());
        button.setAlignment(Pos.CENTER_LEFT);
        button.setStyle(style);
        button.setOnAction(e -> shellController.chooseItem(item));
        return button;
    }

    /** Returns true if the mouse is over part of the window. */
    private boolean isInside(MouseEvent event, Node part) {
        return part.localToScene(part.getBoundsInLocal()).contains(event.getSceneX(), event.getSceneY());
    }
}
