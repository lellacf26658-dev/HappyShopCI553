package ci553.happyshop.client.customer;

import ci553.happyshop.account.Account;
import ci553.happyshop.account.Role;
import ci553.happyshop.account.Session;
import ci553.happyshop.catalogue.Product;
import ci553.happyshop.storageAccess.DatabaseRW;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/** Tests that logging out leaves nothing behind for the next person using the window. */
class CustomerLogoutTest {
    private Session session;
    private CustomerView mockView;
    private CustomerModel model;

    /** Signs a customer in, searches for a TV and adds it to the trolley. */
    @BeforeEach
    void setUp() {
        DatabaseRW mockDatabase = mock(DatabaseRW.class);
        when(mockDatabase.searchProducts("0001")).thenReturn(new ArrayList<>(
                List.of(new Product("0001", "TV", "0001.jpg", 269.00, 100))));
        mockView = mock(CustomerView.class);
        session = new Session();
        model = new CustomerModel(mockDatabase, session);
        model.cusView = mockView;
        session.signIn(new Account("anna", "hash", "salt", Role.CUSTOMER));
        model.search("0001");
        model.addToTrolley();
    }

    /** The session ends. */
    @Test
    void logout_clearsSession() {
        model.logout();

        assertFalse(session.isSignedIn());
    }

    /** The trolley is emptied, both in the model and on screen. */
    @Test
    void logout_emptiesTrolley() {
        model.logout();

        assertTrue(model.getTrolley().getProducts().isEmpty());
        verify(mockView).update(anyString(), anyString(), eq(List.of()), isNull(), eq(""), eq(""));
    }

    /** The last customer's search is cleared too. */
    @Test
    void logout_clearsSearch() {
        model.logout();

        assertTrue(model.getSearchResults().isEmpty());
        assertNull(model.getSelectedProduct());
    }

    /** An open stock shortage pop-up is closed. */
    @Test
    void logout_closesNotifier() {
        model.removeProductNotifier = mock(RemoveProductNotifier.class);

        model.logout();

        verify(model.removeProductNotifier).closeNotifierWindow();
    }

    /** The basket count adds up every unit, and the main window is told whenever it may have changed. */
    @Test
    void itemCount_countsUnitsAndIsZeroAfterLogout() {
        model.addToTrolley(); // a second TV
        assertEquals(2, model.getItemCount());

        model.onUpdated = mock(Runnable.class);
        model.logout();

        assertEquals(0, model.getItemCount());
        verify(model.onUpdated).run();
    }
}
