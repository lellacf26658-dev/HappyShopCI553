package ci553.happyshop.client.customer;

import ci553.happyshop.catalogue.Order;
import ci553.happyshop.catalogue.Product;
import ci553.happyshop.orderManagement.OrderHub;
import ci553.happyshop.orderManagement.OrderState;
import ci553.happyshop.storageAccess.DatabaseRW;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.ArgumentCaptor;
import org.mockito.MockedStatic;

import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * Tests for handling stock shortages in {@link CustomerModel#checkOut()}.
 *
 * DatabaseRW, the view and the pop-up notifier are Mockito mocks, so no database or
 * JavaFX window is needed. OrderHub is a singleton that writes order files, so its
 * static getOrderHub() is mocked too: these tests never change the orders folder.
 *
 * The database mock decides which products are short. The comparison of requested
 * quantity with stock happens in DerbyRW.purchaseStocks(), so it is not tested here.
 */
class CustomerCheckoutTest {

    private static final String MSG_INTRO = "Removed from your trolley due to insufficient stock:\n";

    private DatabaseRW mockDatabase;
    private CustomerView mockView;
    private RemoveProductNotifier mockNotifier;
    private OrderHub mockOrderHub;
    private MockedStatic<OrderHub> orderHubStatic;
    private CustomerModel model;

    /** Creates a model whose collaborators are all mocks. */
    @BeforeEach
    void setUp() {
        mockDatabase = mock(DatabaseRW.class);
        mockView = mock(CustomerView.class);
        mockNotifier = mock(RemoveProductNotifier.class);
        mockOrderHub = mock(OrderHub.class);
        when(mockOrderHub.newOrder(any())).thenAnswer(call ->
                new Order(1, OrderState.ORDERED, "2026-12-23 10:00:00", call.getArgument(0)));
        orderHubStatic = mockStatic(OrderHub.class);
        orderHubStatic.when(OrderHub::getOrderHub).thenReturn(mockOrderHub);

        model = new CustomerModel(mockDatabase);
        model.cusView = mockView;
        model.removeProductNotifier = mockNotifier;
    }

    /** Releases the static mock so it does not affect other test classes. */
    @AfterEach
    void tearDown() {
        orderHubStatic.close();
    }

    /** Creates a product with the given ordered and stock quantities. */
    private static Product product(String id, String description, int ordered, int stock) {
        return new Product(id, description, id + ".jpg", 10.00, ordered, stock);
    }

    /** Puts a TV (0001), a radio (0002) and a toaster (0003) in the trolley. */
    private void fillTrolleyWithThreeProducts() {
        model.getTrolley().addProduct(product("0001", "TV", 6, 100));
        model.getTrolley().addProduct(product("0002", "Radio", 2, 100));
        model.getTrolley().addProduct(product("0003", "Toaster", 1, 100));
    }

    /** Stubs the database so the next checkouts report these products as short of stock. */
    private void databaseReportsShort(Product... shortProducts) {
        when(mockDatabase.purchaseStocks(any())).thenReturn(new ArrayList<>(List.of(shortProducts)));
    }

    /** Returns the product IDs currently in the trolley, in order. */
    private List<String> idsInTrolley() {
        return model.getTrolley().getProducts().stream().map(Product::getProductId).toList();
    }

    /** Returns the trolley text most recently sent to the view. */
    private String lastTrolleyTextShown() {
        ArgumentCaptor<String> trolleyText = ArgumentCaptor.forClass(String.class);
        verify(mockView, atLeastOnce())
                .update(anyString(), anyString(), anyList(), any(), trolleyText.capture(), anyString());
        return trolleyText.getValue();
    }

    // ---------------------------------------------------------------------------------
    // Technique: EQUIVALENCE PARTITIONING
    // Every checkout falls into one of four classes: all items in stock, some items short,
    // all items short, or an empty trolley. One representative of each class is tested.
    // ---------------------------------------------------------------------------------

    /** Class 1: all items in stock, so an order is placed and the trolley is emptied. */
    @Test
    void checkOut_allItemsInStock_placesOrderAndEmptiesTrolley() {
        fillTrolleyWithThreeProducts();
        databaseReportsShort();

        model.checkOut();

        verify(mockOrderHub).newOrder(any());
        assertTrue(idsInTrolley().isEmpty());
        assertEquals("", lastTrolleyTextShown());
    }

    /** Class 1: the shortage pop-up is never shown on success, and an old one is closed. */
    @Test
    void checkOut_allItemsInStock_neverShowsNotifierAndClosesOldOne() {
        fillTrolleyWithThreeProducts();
        databaseReportsShort();

        model.checkOut();

        verify(mockNotifier, never()).showRemovalMsg(anyString());
        verify(mockNotifier).closeNotifierWindow();
    }

    /** Class 2: only the short item is removed, and no order is placed. */
    @Test
    void checkOut_oneItemShort_removesOnlyThatItemAndPlacesNoOrder() {
        fillTrolleyWithThreeProducts();
        databaseReportsShort(product("0001", "TV", 6, 5));

        model.checkOut();

        assertEquals(List.of("0002", "0003"), idsInTrolley());
        assertFalse(lastTrolleyTextShown().contains("0001"));
        assertTrue(lastTrolleyTextShown().contains("0002"));
        verify(mockOrderHub, never()).newOrder(any());
    }

    /** Class 2: the pop-up shows exactly the expected message, once. */
    @Test
    void checkOut_oneItemShort_showsNotifierWithExactMessage() {
        fillTrolleyWithThreeProducts();
        databaseReportsShort(product("0001", "TV", 6, 5));

        model.checkOut();

        verify(mockNotifier).showRemovalMsg(MSG_INTRO + "\u2022 0001, TV (Only 5 available, 6 requested)\n");
    }

    /** Class 3: every item is removed and the message lists them all. */
    @Test
    void checkOut_allItemsShort_emptiesTrolleyAndListsEveryItem() {
        fillTrolleyWithThreeProducts();
        databaseReportsShort(product("0001", "TV", 6, 5), product("0002", "Radio", 2, 1),
                product("0003", "Toaster", 1, 0));

        model.checkOut();

        assertTrue(idsInTrolley().isEmpty());
        assertEquals("Your trolley is empty", lastTrolleyTextShown());
        verify(mockNotifier).showRemovalMsg(MSG_INTRO
                + "\u2022 0001, TV (Only 5 available, 6 requested)\n"
                + "\u2022 0002, Radio (Only 1 available, 2 requested)\n"
                + "\u2022 0003, Toaster (Only 0 available, 1 requested)\n");
        verify(mockOrderHub, never()).newOrder(any());
    }

    /** Class 4: an empty trolley does not use the database, order hub or pop-up. */
    @Test
    void checkOut_emptyTrolley_showsMessageWithoutUsingDatabaseOrNotifier() {
        model.checkOut();

        assertEquals("Your trolley is empty", lastTrolleyTextShown());
        verify(mockDatabase, never()).purchaseStocks(any());
        verify(mockOrderHub, never()).newOrder(any());
        verify(mockNotifier, never()).showRemovalMsg(anyString());
    }

    // ---------------------------------------------------------------------------------
    // Technique: BOUNDARY VALUE ANALYSIS
    // With three products in the trolley, the number that are short can be 0 to 3.
    // Tested at both edges and just inside them: 0, 1, 2 and 3. Zero is the boundary
    // between a successful checkout and a shortage.
    // ---------------------------------------------------------------------------------

    /** The trolley keeps exactly the products that are not short, at every boundary. */
    @ParameterizedTest(name = "{0} of 3 products short")
    @ValueSource(ints = {0, 1, 2, 3})
    void checkOut_numberOfShortItemsAtBoundary_decidesOutcome(int shortCount) {
        fillTrolleyWithThreeProducts();
        Product[] allProducts = {product("0001", "TV", 6, 5), product("0002", "Radio", 2, 1),
                product("0003", "Toaster", 1, 0)};
        databaseReportsShort(List.of(allProducts).subList(0, shortCount).toArray(new Product[0]));

        model.checkOut();

        boolean succeeds = shortCount == 0;
        verify(mockOrderHub, times(succeeds ? 1 : 0)).newOrder(any());
        verify(mockNotifier, times(succeeds ? 0 : 1)).showRemovalMsg(anyString());
        List<String> expectedLeft = succeeds ? List.of() // sold, so the trolley is emptied
                : List.of("0001", "0002", "0003").subList(shortCount, 3);
        assertEquals(expectedLeft, idsInTrolley());
    }

    // ---------------------------------------------------------------------------------
    // Technique: ERROR GUESSING
    // Mistakes that are likely in this kind of code: a pop-up left open, a trolley that
    // cannot be checked out again, the message shown in the wrong place, and a missing notifier.
    // ---------------------------------------------------------------------------------

    /** After a shortage, the remaining items can be checked out successfully. */
    @Test
    void checkOut_againAfterShortage_ordersOnlyRemainingItems() {
        fillTrolleyWithThreeProducts();
        databaseReportsShort(product("0001", "TV", 6, 5));
        model.checkOut();
        databaseReportsShort();

        model.checkOut();

        ArgumentCaptor<ArrayList<Product>> purchased = ArgumentCaptor.captor();
        verify(mockDatabase, times(2)).purchaseStocks(purchased.capture());
        List<String> secondPurchase = purchased.getValue().stream().map(Product::getProductId).sorted().toList();
        assertEquals(List.of("0002", "0003"), secondPurchase);
        verify(mockOrderHub).newOrder(any());
        assertTrue(idsInTrolley().isEmpty());
    }

    /** The shortage message goes to the pop-up, not the search result area. */
    @Test
    void checkOut_itemShort_doesNotWriteShortageIntoSearchResultText() {
        fillTrolleyWithThreeProducts();
        databaseReportsShort(product("0001", "TV", 6, 5));

        model.checkOut();

        assertEquals("Search for a product to continue shopping.", model.getSearchResultProductText());
    }

    /** The pop-up is not closed by the same checkout that opens it. */
    @Test
    void checkOut_itemShort_leavesNotifierOpen() {
        fillTrolleyWithThreeProducts();
        databaseReportsShort(product("0001", "TV", 6, 5));

        model.checkOut();

        verify(mockNotifier, never()).closeNotifierWindow();
    }

    /** Starting a new search closes the pop-up. */
    @Test
    void search_closesNotifier() {
        when(mockDatabase.searchProducts("tv")).thenReturn(new ArrayList<>());

        model.search("tv");

        verify(mockNotifier).closeNotifierWindow();
    }

    /** Adding to the trolley closes the pop-up. */
    @Test
    void addToTrolley_closesNotifier() {
        model.addToTrolley();

        verify(mockNotifier).closeNotifierWindow();
    }

    /** Cancelling the trolley closes the pop-up. */
    @Test
    void cancel_closesNotifier() {
        model.cancel();

        verify(mockNotifier).closeNotifierWindow();
    }

    /** A model without a notifier still removes the short item instead of crashing. */
    @Test
    void checkOut_itemShortWithoutNotifier_stillRemovesItem() {
        model.removeProductNotifier = null;
        fillTrolleyWithThreeProducts();
        databaseReportsShort(product("0001", "TV", 6, 5));

        assertDoesNotThrow(() -> model.checkOut());

        assertEquals(List.of("0002", "0003"), idsInTrolley());
    }
}
