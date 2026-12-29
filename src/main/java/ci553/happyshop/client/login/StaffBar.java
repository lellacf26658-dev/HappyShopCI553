package ci553.happyshop.client.login;

import ci553.happyshop.utility.UIStyle;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.stage.Stage;

/**
 * A small window showing which employee is signed in, with one "Log out" button
 * for all of their windows (picker, order dashboard and warehouse).
 */
public class StaffBar {
    public StaffLogoutModel staffLogoutModel;

    private final Label laStatus = new Label();

    /**
     * Builds and shows the bar.
     *
     * @param window   the window to use
     * @param username the signed-in employee
     */
    public void start(Stage window, String username) {
        update("Signed in as " + username);
        laStatus.setStyle(UIStyle.loginLabelStyle);

        Button btnLogout = new Button("Log out");
        btnLogout.setStyle(UIStyle.buttonStyle);
        btnLogout.setOnAction(e -> staffLogoutModel.logout());

        Region space = new Region(); // pushes the button to the right
        HBox.setHgrow(space, Priority.ALWAYS);
        HBox root = new HBox(10, laStatus, space, btnLogout);
        root.setAlignment(Pos.CENTER_LEFT);
        root.setStyle(UIStyle.userBarStyle);

        window.setScene(new Scene(root, UIStyle.staffBarWinWidth, UIStyle.userBarHeight));
        window.setTitle("🛒 HappyShop Staff");
        // Closing the bar means logging out; otherwise there would be no way to do so
        window.setOnCloseRequest(e -> {
            e.consume(); // logging out closes the window, if it is allowed
            staffLogoutModel.logout();
        });
        window.show();
    }

    /** Replaces the text in the bar, e.g. to explain why logging out was refused. */
    public void update(String message) {
        laStatus.setText(message);
    }
}
