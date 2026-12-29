package ci553.happyshop.client.customer;

import org.junit.jupiter.api.Test;
import org.mockito.InOrder;

import static org.mockito.Mockito.*;

/** Tests the "Log out" action in {@link CustomerController}. */
class CustomerControllerTest {

    /** The model is cleared before the login window comes back. */
    @Test
    void logOut_clearsModelThenReturnsToLogin() {
        CustomerController controller = new CustomerController();
        controller.cusModel = mock(CustomerModel.class);
        controller.onLoggedOut = mock(Runnable.class);

        controller.doAction("Log out");

        InOrder order = inOrder(controller.cusModel, controller.onLoggedOut);
        order.verify(controller.cusModel).logout();
        order.verify(controller.onLoggedOut).run();
    }
}
