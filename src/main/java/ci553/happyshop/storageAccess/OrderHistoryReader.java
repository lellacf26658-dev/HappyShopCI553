package ci553.happyshop.storageAccess;

import ci553.happyshop.catalogue.OrderSummary;
import ci553.happyshop.orderManagement.OrderState;
import ci553.happyshop.utility.StorageLocation;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Stream;

/**
 * Finds a customer's past orders by reading the order files.
 *
 * The files are the only record of an order's items, dates and state, so reading them directly
 * means the history can never disagree with what the picker and dashboard are working from.
 * The layout it reads is the one written by Order.orderDetails().
 */
public class OrderHistoryReader {
    private static final String CUSTOMER = "Customer";
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    // An item line written by ProductListFormatter, e.g. " 0004    Watch              ( 2) £  59.98"
    // Group 1 is the description and group 2 is the quantity.
    private static final Pattern ITEM_LINE = Pattern.compile("^ \\S+\\s+(.*?)\\s*\\(\\s*(\\d+)\\) £.*$");

    private final List<Path> folders;

    /** Reads the real order folders: ordered, progressing and collected. */
    public OrderHistoryReader() {
        this(List.of(StorageLocation.orderedPath, StorageLocation.progressingPath, StorageLocation.collectedPath));
    }

    /**
     * Lets tests use temporary folders.
     *
     * @param folders the folders to look for order files in
     */
    OrderHistoryReader(List<Path> folders) {
        this.folders = folders;
    }

    /**
     * Finds every order placed by one customer.
     *
     * @param username the customer's username
     * @return their orders, newest first; empty if there are none
     */
    public List<OrderSummary> findByCustomer(String username) {
        List<OrderSummary> orders = new ArrayList<>();
        for (Path folder : folders) {
            for (Path file : orderFilesIn(folder)) {
                OrderSummary order = readIfPlacedBy(username, file);
                if (order != null) {
                    orders.add(order);
                }
            }
        }
        // Times are only saved to the second, so the order ID decides between equal times
        orders.sort(Comparator.comparing(OrderSummary::orderedAt)
                .thenComparing(OrderSummary::orderId)
                .reversed());
        return orders;
    }

    /** Lists the order files in a folder, e.g. 12.txt. Other files, such as 12_temp.txt, are ignored. */
    private List<Path> orderFilesIn(Path folder) {
        if (!Files.isDirectory(folder)) {
            return List.of();
        }
        try (Stream<Path> files = Files.list(folder)) {
            return files.filter(file -> file.getFileName().toString().matches("\\d+\\.txt")).toList();
        } catch (IOException e) {
            System.out.println("Error reading " + folder + ", " + e.getMessage());
            return List.of();
        }
    }

    /**
     * Reads one order file.
     *
     * @return the order, or null if it belongs to someone else, to a guest, or cannot be read.
     *         One damaged file is skipped so that it does not hide the customer's other orders.
     */
    private OrderSummary readIfPlacedBy(String username, Path file) {
        try {
            List<String> lines = Files.readAllLines(file);
            int itemsStart = lines.indexOf("Items:");
            if (itemsStart < 0) {
                return null;
            }
            // Only lines above "Items:" are details, so a product description can never pose as one
            Map<String, String> details = readDetails(lines.subList(0, itemsStart));
            if (!username.equals(details.get(CUSTOMER))) {
                return null;
            }
            List<String> itemLines = lines.subList(itemsStart + 1, lines.size());
            return new OrderSummary(
                    Integer.parseInt(details.get("Order ID")),
                    LocalDateTime.parse(details.get("OrderedDateTime"), DATE_FORMAT),
                    readItems(itemLines),
                    readTotal(itemLines),
                    OrderState.valueOf(details.get("State")));
        } catch (IOException | RuntimeException e) { // RuntimeException: a missing or badly formed value
            System.out.println("Could not read order file " + file + ", " + e.getMessage());
            return null;
        }
    }

    /** Splits lines such as "State: ORDERED" into a name and a value. */
    private Map<String, String> readDetails(List<String> lines) {
        Map<String, String> details = new HashMap<>();
        for (String line : lines) {
            String[] parts = line.split(":", 2); // 2: only split at the first colon, as times contain colons
            if (parts.length == 2) {
                details.put(parts[0].trim(), parts[1].trim());
            }
        }
        return details;
    }

    /** Reads the products. Lines that are not products, such as the total, do not match the pattern. */
    private List<OrderSummary.Item> readItems(List<String> lines) {
        List<OrderSummary.Item> items = new ArrayList<>();
        for (String line : lines) {
            Matcher matcher = ITEM_LINE.matcher(line);
            if (matcher.matches()) {
                items.add(new OrderSummary.Item(matcher.group(1), Integer.parseInt(matcher.group(2))));
            }
        }
        return items;
    }

    /** Reads the total, which is the amount after the last pound sign in the file. */
    private double readTotal(List<String> lines) {
        String text = String.join("\n", lines);
        String amount = text.substring(text.lastIndexOf('£') + 1).trim();
        return Double.parseDouble(amount.replace(',', '.')); // some countries' settings write 9,99
    }
}
