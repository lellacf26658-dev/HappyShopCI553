package ci553.happyshop.client.customer;

import ci553.happyshop.account.Account;
import ci553.happyshop.account.Role;
import ci553.happyshop.account.Session;
import ci553.happyshop.catalogue.Order;
import ci553.happyshop.catalogue.Product;
import ci553.happyshop.orderManagement.OrderHub;
import ci553.happyshop.orderManagement.OrderState;
import ci553.happyshop.storageAccess.DatabaseRW;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.mockito.MockedStatic;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/** Tests how {@link CustomerModel} supports order history and the wishlist's Add to trolley button. */
class CustomerAccountFeaturesTest {
    private final Session session = new Session();
    private final DatabaseRW mockDatabase = mock(DatabaseRW.class);
    private CustomerModel model;

    @BeforeEach
    void setUp() {
        when(mockDatabase.purchaseStocks(any())).thenReturn(new ArrayList<>()); // everything is in stock
        model = new CustomerModel(mockDatabase, session);
        model.cusView = mock(CustomerView.class);
    }

    private static Product tvWithStock(int stock) {
        return new Product("0001", "TV", "0001.jpg", 269.00, stock);
    }

    /** Checks out one TV with OrderHub mocked, so that no order file is written. */
    private OrderHub checkOutOneTv() {
        OrderHub mockHub = mock(OrderHub.class);
        Order order = new Order(1, OrderState.ORDERED, "2026-12-29 10:00:00", new ArrayList<>());
        when(mockHub.newOrder(any())).thenReturn(order);
        when(mockHub.newOrder(any(), anyString())).thenReturn(order);
        try (MockedStatic<OrderHub> hubStatic = mockStatic(OrderHub.class)) {
            hubStatic.when(OrderHub::getOrderHub).thenReturn(mockHub);
            model.addToTrolley(tvWithStock(100));
            model.checkOut();
        }
        return mockHub;
    }

    /** A signed-in customer's order is linked to their username. */
    @Test
    void checkOut_signedIn_linksOrderToCustomer() {
        session.signIn(new Account("anna", "hash", "salt", Role.CUSTOMER));

        verify(checkOutOneTv()).newOrder(any(), eq("anna"));
    }

    /** A guest can still check out, and the order has no username. */
    @Test
    void checkOut_guest_placesOrderWithoutCustomer() {
        OrderHub hub = checkOutOneTv();

        verify(hub).newOrder(any());
        verify(hub, never()).newOrder(any(), anyString());
    }

    /** Boundary: one left in stock can be added, and adding it again merges the lines. */
    @Test
    void addToTrolley_fromWishlist_addsAndMerges() {
        model.addToTrolley(tvWithStock(1));
        model.addToTrolley(tvWithStock(1));

        assertEquals(1, model.getTrolley().getProducts().size());
        assertEquals(2, model.getTrolley().getProducts().get(0).getOrderedQuantity());
    }

    /** Boundary: a sold-out product is refused with a message. */
    @Test
    void addToTrolley_soldOut_isRefusedWithMessage() {
        model.addToTrolley(tvWithStock(0));

        assertTrue(model.getTrolley().getProducts().isEmpty());
        assertEquals("TV is out of stock.", model.getSearchResultProductText());
    }
}
