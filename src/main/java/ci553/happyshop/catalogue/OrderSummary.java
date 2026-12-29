package ci553.happyshop.catalogue;

import ci553.happyshop.orderManagement.OrderState;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Locale;
import java.util.stream.Collectors;

/**
 * One row of a customer's order history. It is read-only data, which is what a record is for;
 * Order is not reused because it describes a new order that is still being processed.
 *
 * @param orderId   the order ID
 * @param orderedAt when the order was placed
 * @param items     what was ordered
 * @param total     the total price in pounds
 * @param state     the current state
 */
public record OrderSummary(int orderId, LocalDateTime orderedAt, List<Item> items, double total, OrderState state) {

    private static final DateTimeFormatter DATE_TEXT = DateTimeFormatter.ofPattern("MMM dd, yyyy, HH:mm", Locale.ENGLISH);

    /** One product in the order. */
    public record Item(String description, int quantity) { }

    /** Copies the list, so the summary cannot be changed from outside. */
    public OrderSummary {
        items = List.copyOf(items);
    }

    /** Returns when the order was placed, e.g. "Dec 18, 2026, 09:30". */
    public String dateText() {
        return orderedAt.format(DATE_TEXT);
    }

    /** Returns the state as normal words, e.g. "Collected" rather than COLLECTED. */
    public String stateText() {
        String name = state.name();
        return name.charAt(0) + name.substring(1).toLowerCase(Locale.ROOT);
    }

    /** Returns the items on one line, e.g. "Toaster, Watch × 2". A quantity of 1 is not shown. */
    public String itemsText() {
        return items.stream()
                .map(item -> item.quantity() == 1
                        ? item.description()
                        : item.description() + " × " + item.quantity())
                .collect(Collectors.joining(", "));
    }
}
