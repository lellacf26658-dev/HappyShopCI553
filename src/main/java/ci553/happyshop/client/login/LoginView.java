package ci553.happyshop.client.login;

import ci553.happyshop.utility.UIStyle;
import ci553.happyshop.utility.WinPosManager;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.PasswordField;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/**
 * The login window: one card for both signing in and creating an account.
 * It only shows things and passes on what the user typed; LoginModel makes the decisions.
 *
 * The window is hidden while its user is signed in, and shown again when they log out.
 */
public class LoginView {
    public LoginController loginController;

    private final int WIDTH = UIStyle.loginWinWidth;
    private final int HEIGHT = UIStyle.loginWinHeight;
    private static final int CARD_WIDTH = 420;

    private TextField tfUsername;
    private PasswordField pfPassword; // shows dots instead of the characters typed
    private Label laMessage;          // the error box, hidden when there is nothing to say
    private Stage viewWindow;         // null in the AppShell, which shows this as a page
    private StackPane root;

    /** Returns the login page's layout, creating it the first time. */
    public Parent getRoot() {
        if (root == null) {
            root = new StackPane(createCard()); // a StackPane centres the card
            root.setStyle(UIStyle.loginPageStyle);
        }
        return root;
    }

    /**
     * Builds and shows the login window.
     *
     * @param window the window to use
     */
    public void start(Stage window) {
        window.setScene(new Scene(getRoot(), WIDTH, HEIGHT));
        window.setTitle("HappyShop Sign in");
        WinPosManager.registerWindow(window, WIDTH, HEIGHT);
        window.show();
        viewWindow = window;
    }

    /** Builds the white card in the middle of the window, from top to bottom. */
    private VBox createCard() {
        Label laShop = new Label("HappyShop");
        laShop.setStyle(UIStyle.loginShopNameStyle);
        Label laTitle = new Label("Sign in");
        laTitle.setStyle(UIStyle.loginTitleStyle);
        Label laHint = new Label("Sign in or create an account to get started.");
        laHint.setStyle(UIStyle.loginHintStyle);
        VBox vbHeading = new VBox(2, laShop, laTitle, laHint);

        tfUsername = new TextField();
        pfPassword = new PasswordField();
        VBox vbUsername = createField("Username", "Enter username", tfUsername);
        VBox vbPassword = createField("Password", "Enter password", pfPassword);

        laMessage = new Label();
        laMessage.setStyle(UIStyle.loginMessageStyle);
        laMessage.setWrapText(true);
        laMessage.setMaxWidth(Double.MAX_VALUE);
        update(""); // hidden until there is a message

        Button btnSignIn = createButton("Sign in", UIStyle.loginPrimaryBtnStyle);
        btnSignIn.setDefaultButton(true); // pressing Enter signs in
        btnSignIn.setOnAction(e -> loginController.doSignIn(tfUsername.getText(), pfPassword.getText()));
        Button btnCreate = createButton("Create account", UIStyle.loginSecondaryBtnStyle);
        btnCreate.setOnAction(e -> loginController.doCreateAccount(tfUsername.getText(), pfPassword.getText()));
        HBox hbBtns = new HBox(12, btnSignIn, btnCreate);

        VBox card = new VBox(16, vbHeading, vbUsername, vbPassword, laMessage, hbBtns);
        card.setPadding(new Insets(32));
        card.setMaxSize(CARD_WIDTH, VBox.USE_PREF_SIZE); // stops the StackPane stretching the card
        card.setAlignment(Pos.TOP_LEFT);
        card.setStyle(UIStyle.loginCardStyle);
        return card;
    }

    /** Puts a label above a text box. Used for both the username and the password. */
    private VBox createField(String name, String prompt, TextField field) {
        Label label = new Label(name);
        label.setStyle(UIStyle.loginLabelStyle);
        label.setLabelFor(field); // lets screen readers announce the name of the box
        field.setPromptText(prompt);
        field.setStyle(UIStyle.loginFieldStyle);
        return new VBox(6, label, field);
    }

    /** Creates a button that shares the card's width equally with the other one. */
    private Button createButton(String text, String style) {
        Button button = new Button(text);
        button.setStyle(style);
        button.setPrefWidth(CARD_WIDTH); // equal preferred widths, so both shrink to half
        button.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(button, Priority.ALWAYS);
        return button;
    }

    /**
     * Shows a message in the box above the buttons.
     *
     * @param message what to say; an empty message hides the box
     */
    public void update(String message) {
        laMessage.setText(message);
        laMessage.setVisible(!message.isEmpty());
        laMessage.setManaged(!message.isEmpty()); // an unmanaged label takes up no space
    }

    /** Hides the window and forgets what was typed, so the password is not left on screen. */
    public void hide() {
        clear();
        viewWindow.hide();
    }

    /** Forgets what was typed and any message, so nothing is left for the next person. */
    public void clear() {
        tfUsername.clear();
        pfPassword.clear();
        update("");
    }

    /** Puts the cursor in the username box, ready to type. */
    public void focusUsername() {
        tfUsername.requestFocus();
    }

    /** Shows the empty login window again, ready for the next user. */
    public void showAgain() {
        viewWindow.show();
        focusUsername();
    }

    /** Returns the window's left edge, so the next windows can open in the same place. */
    public double getX() { return viewWindow.getX(); }

    /** Returns the window's top edge. */
    public double getY() { return viewWindow.getY(); }
}
