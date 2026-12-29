package ci553.happyshop;

import ci553.happyshop.client.Main;
import javafx.application.Application;

/**
 * Starts the original version of HappyShop, where each client has its own window.
 *
 * It opens two login windows, so a customer and an employee can be signed in side by side. When the
 * customer checks out, the employee's picker and order dashboard update at once, which shows the
 * Observer pattern (see OrderHub) working across windows.
 *
 * To use HappyShop normally, in one window, run Launcher instead.
 */
public class DemoLauncher {
    /**
     * Launches the original Main application.
     * @param args Command line arguments.
     */
    public static void main(String[] args) {
        Application.launch(Main.class, args);
    }
}
