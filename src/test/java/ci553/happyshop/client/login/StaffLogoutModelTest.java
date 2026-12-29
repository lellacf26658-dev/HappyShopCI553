package ci553.happyshop.client.login;

import ci553.happyshop.account.Account;
import ci553.happyshop.account.Role;
import ci553.happyshop.account.Session;
import ci553.happyshop.client.picker.PickerModel;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

/** Tests when an employee can log out. The picker and the bar are Mockito mocks. */
class StaffLogoutModelTest {
    private final Session session = new Session();
    private final PickerModel mockPicker = mock(PickerModel.class);
    private final StaffBar mockBar = mock(StaffBar.class);
    private final Runnable mockOnLoggedOut = mock(Runnable.class);
    private StaffLogoutModel model;

    /** Signs an employee in. */
    @BeforeEach
    void setUp() {
        session.signIn(new Account("employee", "hash", "salt", Role.EMPLOYEE));
        model = new StaffLogoutModel(session, mockPicker, mockOnLoggedOut);
        model.staffBar = mockBar;
    }

    /** With no order in progress, the session ends and the windows close. */
    @Test
    void logout_noOrderInProgress_endsSession() {
        when(mockPicker.hasOrderInProgress()).thenReturn(false);

        model.logout();

        assertFalse(session.isSignedIn());
        verify(mockOnLoggedOut).run();
    }

    /** An unfinished order blocks logging out, and the employee is told why. */
    @Test
    void logout_orderInProgress_isRefusedWithReason() {
        when(mockPicker.hasOrderInProgress()).thenReturn(true);

        model.logout();

        assertTrue(session.isSignedIn());
        verify(mockOnLoggedOut, never()).run();
        verify(mockBar).update("Complete the picker's order before logging out.");
    }
}
