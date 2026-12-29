package ci553.happyshop.client.login;

import ci553.happyshop.account.Session;
import ci553.happyshop.client.picker.PickerModel;

/**
 * Decides whether an employee can log out. Uses no JavaFX, so tests need no window.
 */
public class StaffLogoutModel {
    public StaffBar staffBar; // the view

    private final Session session;
    private final PickerModel pickerModel;
    private final Runnable onLoggedOut;

    /**
     * @param session     who is signed in
     * @param pickerModel this employee's picker, which may be part-way through an order
     * @param onLoggedOut what to run after logging out, e.g. close the staff windows
     */
    public StaffLogoutModel(Session session, PickerModel pickerModel, Runnable onLoggedOut) {
        this.session = session;
        this.pickerModel = pickerModel;
        this.onLoggedOut = onLoggedOut;
    }

    /**
     * Logs the employee out, unless their picker has an order in progress. That order is locked
     * to this picker, so leaving it would mean nobody could finish it. PickerView already
     * refuses to close its window for the same reason.
     */
    public void logout() {
        if (pickerModel.hasOrderInProgress()) {
            staffBar.update("Complete the picker's order before logging out.");
            return;
        }
        session.signOut();
        onLoggedOut.run();
    }
}
