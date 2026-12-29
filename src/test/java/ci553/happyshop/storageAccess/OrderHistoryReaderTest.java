package ci553.happyshop.storageAccess;

import ci553.happyshop.catalogue.Order;
import ci553.happyshop.catalogue.OrderSummary;
import ci553.happyshop.catalogue.Product;
import ci553.happyshop.orderManagement.OrderState;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests order history using real order files in a temporary folder. The files are written by
 * the same code the shop uses, so these tests fail if the format and the reader stop matching.
 */
class OrderHistoryReaderTest {
    private static final Product WATCH = new Product("0004", "Watch", "0004.jpg", 29.99, 2, 100);
    private static final Product TV = new Product("0001", "40 inch TV", "0001.jpg", 269.00, 1, 100);

    @TempDir
    Path folder;
    private Path ordered, progressing, collected;
    private OrderHistoryReader reader;

    /** Creates the three empty order folders. */
    @BeforeEach
    void setUp() throws IOException {
        ordered = Files.createDirectory(folder.resolve("ordered"));
        progressing = Files.createDirectory(folder.resolve("progressing"));
        collected = Files.createDirectory(folder.resolve("collected"));
        reader = new OrderHistoryReader(List.of(ordered, progressing, collected));
    }

    /** Saves a new order in the same way as OrderHub. A null username means a guest. */
    private void placeOrder(int id, String username, String dateTime, Product... products) {
        Order order = new Order(id, OrderState.ORDERED, dateTime, new ArrayList<>(List.of(products)), username);
        OrderFileManager.createOrderFile(ordered, id, order.orderDetails());
    }

    /** Returns the IDs of a customer's orders, in the order they are listed. */
    private List<Integer> idsFor(String username) {
        return reader.findByCustomer(username).stream().map(OrderSummary::orderId).toList();
    }

    /** Every detail shown on the page is read back correctly. */
    @Test
    void order_hasAllDetails() {
        placeOrder(7, "anna", "2026-12-18 09:30:15", TV, WATCH);

        OrderSummary order = reader.findByCustomer("anna").get(0);

        assertEquals(7, order.orderId());
        assertEquals(LocalDateTime.of(2026, 12, 18, 9, 30, 15), order.orderedAt());
        assertEquals("40 inch TV, Watch × 2", order.itemsText());
        assertEquals(328.98, order.total(), 0.001);
        assertEquals(OrderState.ORDERED, order.state());
    }

    /** Only the customer's own orders are returned: not other customers', guests' or similar names'. */
    @Test
    void onlyOwnOrdersAreReturned() {
        placeOrder(1, "anna", "2026-12-01 10:00:00", TV);
        placeOrder(2, "ben", "2026-12-02 10:00:00", TV);
        placeOrder(3, null, "2026-12-03 10:00:00", TV);
        placeOrder(4, "anna2", "2026-12-04 10:00:00", TV);

        assertEquals(List.of(1), idsFor("anna"));
        assertEquals(List.of(2), idsFor("ben"));
    }

    /** Newest first by date, even when the IDs are in a different order or the folders differ. */
    @Test
    void ordersAreNewestFirst() {
        placeOrder(1, "anna", "2026-12-10 10:00:00", TV);
        placeOrder(2, "anna", "2026-12-18 10:00:00", TV);
        placeOrder(3, "anna", "2026-12-02 10:00:00", TV);
        OrderFileManager.updateAndMoveOrderFile(2, OrderState.PROGRESSING, ordered, progressing);

        assertEquals(List.of(2, 1, 3), idsFor("anna"));
    }

    /** Boundary: orders placed in the same second are sorted by ID, comparing numbers and not text. */
    @Test
    void sameSecond_higherIdFirst() {
        placeOrder(9, "anna", "2026-12-10 10:00:00", TV);
        placeOrder(10, "anna", "2026-12-10 10:00:00", TV);

        assertEquals(List.of(10, 9), idsFor("anna"));
    }

    /** The order stays linked to its customer as staff process it, and the current state is shown. */
    @Test
    void stateChanges_keepCustomerAndShowCurrentState() {
        placeOrder(1, "anna", "2026-12-10 10:00:00", WATCH);

        OrderFileManager.updateAndMoveOrderFile(1, OrderState.PROGRESSING, ordered, progressing);
        assertEquals(OrderState.PROGRESSING, reader.findByCustomer("anna").get(0).state());

        OrderFileManager.updateAndMoveOrderFile(1, OrderState.COLLECTED, progressing, collected);
        assertEquals(OrderState.COLLECTED, reader.findByCustomer("anna").get(0).state());
        assertEquals("Watch × 2", reader.findByCustomer("anna").get(0).itemsText());
    }

    /** Guest files keep the original layout, so orders made before accounts existed still work. */
    @Test
    void guestOrder_hasNoCustomerLine() throws IOException {
        placeOrder(1, null, "2026-12-10 10:00:00", TV);

        assertFalse(Files.readString(ordered.resolve("1.txt")).contains("Customer"));
    }

    /** Error guessing: brackets in a description are not mistaken for the quantity. */
    @Test
    void descriptionWithBrackets_isReadCorrectly() {
        placeOrder(1, "anna", "2026-12-10 10:00:00", new Product("0013", "Cable (2) pack", "x.jpg", 5.00, 3, 9));

        assertEquals("Cable (2) pack × 3", reader.findByCustomer("anna").get(0).itemsText());
    }

    /** Error guessing: a damaged file is skipped without hiding the good orders. */
    @Test
    void damagedFile_isSkipped() throws IOException {
        placeOrder(1, "anna", "2026-12-10 10:00:00", TV);
        Files.writeString(ordered.resolve("2.txt"), "Order ID: 2\nCustomer: anna\nItems:\n");
        Files.writeString(ordered.resolve("3.txt"), "");

        assertEquals(List.of(1), idsFor("anna"));
    }

    /** With no orders, or no order folders at all, the history is empty. */
    @Test
    void noOrders_returnsEmptyList() {
        assertTrue(idsFor("anna").isEmpty());
        assertTrue(new OrderHistoryReader(List.of(folder.resolve("missing"))).findByCustomer("anna").isEmpty());
    }
}
