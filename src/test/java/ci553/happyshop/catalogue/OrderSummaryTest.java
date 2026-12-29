package ci553.happyshop.catalogue;

import ci553.happyshop.orderManagement.OrderState;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

/** Tests the text that {@link OrderSummary} provides for the orders table. */
class OrderSummaryTest {

    /** Single-digit days, hours and minutes keep their leading zero, as in the wireframe. */
    @Test
    void dateText_hasDateAndTime() {
        OrderSummary order = new OrderSummary(1, LocalDateTime.of(2026, 12, 2, 9, 5, 59), List.of(), 0,
                OrderState.ORDERED);

        assertEquals("Dec 02, 2026, 09:05", order.dateText());
    }

    /** Every state is shown as a normal word. */
    @ParameterizedTest
    @CsvSource({"ORDERED, Ordered", "PROGRESSING, Progressing", "COLLECTED, Collected"})
    void stateText_isReadable(OrderState state, String expected) {
        assertEquals(expected, new OrderSummary(1, LocalDateTime.now(), List.of(), 0, state).stateText());
    }
}
