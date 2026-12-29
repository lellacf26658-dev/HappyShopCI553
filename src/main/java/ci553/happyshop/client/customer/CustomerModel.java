package ci553.happyshop.client.customer;

import ci553.happyshop.account.Session;
import ci553.happyshop.catalogue.Order;
import ci553.happyshop.catalogue.OrganisedTrolley;
import ci553.happyshop.catalogue.Product;
import ci553.happyshop.catalogue.Trolley;
import ci553.happyshop.storageAccess.DatabaseRW;
import ci553.happyshop.orderManagement.OrderHub;
import ci553.happyshop.utility.StorageLocation;
import ci553.happyshop.utility.ProductListFormatter;

import java.nio.file.Path;
import java.nio.file.Paths;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

// Extensions implemented here: the organised trolley (see OrganisedTrolley),
// flexible search by product ID or keyword (see search() and selectProduct()),
// and handling stock shortages at checkout (see checkOut() and handleStockShortage()).
public class CustomerModel {
    public CustomerView cusView; //part of MVC
    public RemoveProductNotifier removeProductNotifier; // pop-up for stock shortages, injected like cusView
                                                        // so tests can replace it with a mock; may be null
    private DatabaseRW databaseRW; //Interface type, not specific implementation
                                  //Benefits: Flexibility: Easily change the database implementation.

    private ArrayList<Product> searchResults = new ArrayList<>(); // in-stock products found by the last search
    private Product selectedProduct = null; // the search result the customer has chosen to add to the trolley
    private Trolley trolley =  new OrganisedTrolley(); // holds the products currently in the customer's trolley
                                                      // (merged by product ID and sorted, see OrganisedTrolley)

    // Data passed to CustomerView for UI updates (including search, trolley and receipt page)
    private String searchResultImageName = "imageHolder.jpg";
                    // Image file name representing the current search result.
                    // - Product image if a product is found
                   // - Default placeholder image otherwise
    private String searchResultProductText = "No product has been searched yet";
                  // Textual representation of the product from the search result.
                  // - Shows product details (e.g. "0001, 40-inch TV, ...") if found
                 // - Otherwise shows a status message
    private String trolleyContentsText = "";
                 // Textual representation of current trolley contents,
                 // used for display in the Trolley page
    private String receiptContentsText = "";
                 // Textual representation of the generated receipt after checkout,
                // used for display in the Receipt page

    public Runnable onUpdated = () -> { }; // also told about every change, e.g. the AppShell's basket count

    private final Session session; // who is signed in to this customer window

    /** Creates a model with nobody signed in, e.g. for tests that do not need an account. */
    public CustomerModel(DatabaseRW databaseRW){
        this(databaseRW, new Session());
    }

    /**
     * Dependency Injection via constructor.
     *
     * @param databaseRW access to the products
     * @param session    who is signed in to this customer window
     */
    public CustomerModel(DatabaseRW databaseRW, Session session){
        this.databaseRW = databaseRW;
        this.session = session;
    }

    /**
     * Searches for products by product ID or keyword, using one combined query.
     *
     * The query is passed in by the controller, so the model does not read UI controls
     * directly (keeping MVC layers separate, and making search testable without JavaFX).
     *
     * DatabaseRW.searchProducts() first tries an exact ID match, then a keyword search
     * on the description. Products that are out of stock are left out of the results.
     * If exactly one product is found it is selected automatically; otherwise the
     * customer chooses one from the results list.
     * Any open stock shortage pop-up is closed, because the customer has moved on.
     *
     * @param query the product ID or keyword typed by the customer
     */
    void search(String query){
        closeNotifier();
        searchResults.clear();
        selectedProduct = null;

        String trimmedQuery = query == null ? "" : query.trim();
        if(trimmedQuery.isEmpty()){
            searchResultProductText = "Please type a product ID or keyword";
            System.out.println("Please type a product ID or keyword.");
            updateView();
            return;
        }

        for(Product p : databaseRW.searchProducts(trimmedQuery)){
            if(p.getStockQuantity() > 0){
                searchResults.add(p);
            }
        }

        if(searchResults.isEmpty()){
            searchResultProductText = "No products found for \"" + trimmedQuery + "\"";
        }
        else if(searchResults.size() == 1){
            selectedProduct = searchResults.get(0);
            searchResultProductText = describe(selectedProduct);
        }
        else{
            searchResultProductText = searchResults.size() + " products found.\nSelect one to add to your trolley.";
        }
        System.out.println(searchResultProductText);
        updateView();
    }

    /**
     * Selects one of the current search results, ready to be added to the trolley.
     * Products that are not in the current results are ignored.
     *
     * @param product the product the customer picked from the results list
     */
    void selectProduct(Product product){
        if(product != null && searchResults.contains(product)){
            selectedProduct = product;
            searchResultProductText = describe(product);
            updateView();
        }
    }

    // Builds the text shown for a selected product, e.g. ID, description, price and low-stock warning.
    private String describe(Product product){
        String baseInfo = String.format("Product_Id: %s\n%s,\nPrice: £%.2f",
                product.getProductId(), product.getProductDescription(), product.getUnitPrice());
        int stock = product.getStockQuantity();
        String quantityInfo = stock < 100 ? String.format("\n%d units left.", stock) : "";
        return baseInfo + quantityInfo;
    }

    /**
     * Adds the selected search result to the trolley, or shows a message if nothing is selected.
     * Any open stock shortage pop-up is closed, because the trolley it describes is changing.
     */
    void addToTrolley(){
        closeNotifier();
        if(selectedProduct != null){
            putInTrolley(selectedProduct);
        }
        else{
            searchResultProductText = searchResults.isEmpty()
                    ? "Please search for an available product before adding to trolley"
                    : "Please select a product from the results before adding to trolley";
            System.out.println("must search and select an available product before add to trolley");
        }
        receiptContentsText =""; // Clear receipt to switch back to trolleyPage (receipt shows only when not empty)
        updateView();
    }

    /**
     * Adds a product straight to the trolley, without searching for it first. Used by the wishlist.
     * A wishlist can hold products that have sold out, so those are refused with a message.
     *
     * @param product the product to add, with its latest stock quantity
     * @return true if added; false if it is out of stock
     */
    boolean addToTrolley(Product product){
        closeNotifier();
        boolean inStock = product.getStockQuantity() > 0;
        if(inStock){
            putInTrolley(product);
        }
        else{
            searchResultProductText = product.getProductDescription() + " is out of stock.";
        }
        receiptContentsText =""; // Clear receipt to switch back to trolleyPage
        updateView();
        return inStock;
    }

    /**
     * Puts a product in the trolley and rebuilds the trolley text. The OrganisedTrolley merges it
     * with any line that has the same product ID and keeps the trolley sorted by product ID.
     */
    private void putInTrolley(Product product){
        trolley.addProduct(product);
        trolleyContentsText = ProductListFormatter.buildString(trolley.getProducts());
    }

    /**
     * Checks out the trolley.
     *
     * - All products in stock: the stock is reduced, an order is created, the trolley is
     *   emptied, the receipt is shown and any open stock shortage pop-up is closed.
     * - Some products short of stock: no stock is changed and no order is created. The short
     *   products are removed from the trolley and the customer is told in a pop-up, so they
     *   can check out what is left (see handleStockShortage()).
     * - Empty trolley: a message is shown and the database is not used.
     */
    public void checkOut()  {
        if(!trolley.getProducts().isEmpty()){
            // Group the products in the trolley by productId to optimize stock checking
            // Check the database for sufficient stock for all products in the trolley.
            // If any products are insufficient, the update will be rolled back.
            // If all products are sufficient, the database will be updated, and insufficientProducts will be empty.
            ArrayList<Product> groupedProducts= groupProductsById(trolley.getProducts());
            ArrayList<Product> insufficientProducts= databaseRW.purchaseStocks(groupedProducts);

            if(insufficientProducts.isEmpty()){ // If stock is sufficient for all products
                closeNotifier(); // a pop-up from an earlier failed checkout is now out of date
                //get OrderHub and tell it to make a new Order
                OrderHub orderHub =OrderHub.getOrderHub();
                // Link the order to the signed-in customer, so it appears in their order history
                Order theOrder = session.isSignedIn()
                        ? orderHub.newOrder(trolley.getProducts(), session.getAccount().getUsername())
                        : orderHub.newOrder(trolley.getProducts());
                trolley.clear();
                trolleyContentsText ="";
                clearSearch(); // stock levels have changed, so old results may be out of date
                searchResultProductText ="Thank you for shopping with us.";
                receiptContentsText = String.format(
                        "Order_ID: %s\nOrdered_Date_Time: %s\n%s",
                        theOrder.getOrderId(),
                        theOrder.getOrderedDateTime(),
                        ProductListFormatter.buildString(theOrder.getProductList())
                );
                System.out.println(receiptContentsText);
            }
            else{ // Some products have insufficient stock
                handleStockShortage(insufficientProducts);
            }
        }
        else{
            trolleyContentsText = "Your trolley is empty";
            System.out.println("Your trolley is empty");
        }
        updateView();
    }

    /**
     * Handles a checkout that failed because some products are short of stock.
     * Removes those products from the trolley, updates the trolley text,
     * and tells the customer what was removed in a pop-up.
     *
     * @param insufficientProducts the short products, each holding the requested quantity
     *                             and the latest stock quantity from the database
     */
    private void handleStockShortage(List<Product> insufficientProducts){
        removeFromTrolley(insufficientProducts);
        trolleyContentsText = trolley.getProducts().isEmpty()
                ? "Your trolley is empty"
                : ProductListFormatter.buildString(trolley.getProducts());

        clearSearch(); // stock levels have changed, so old results may be out of date
        searchResultProductText = "Search for a product to continue shopping.";

        String removalMsg = buildRemovalMsg(insufficientProducts);
        System.out.println(removalMsg);
        if(removeProductNotifier != null){
            removeProductNotifier.showRemovalMsg(removalMsg);
        }
    }

    /**
     * Removes every trolley line whose product ID matches one of the given products.
     * IDs are compared because purchaseStocks() works on copies, not the trolley's own objects.
     *
     * @param productsToRemove the products to take out of the trolley
     */
    private void removeFromTrolley(List<Product> productsToRemove){
        for(Product p : productsToRemove){
            trolley.getProducts().removeIf(line -> line.getProductId().equals(p.getProductId()));
        }
    }

    /**
     * Builds the pop-up message listing each removed product with its available
     * and requested quantities.
     *
     * @param insufficientProducts the products that were short of stock
     * @return the message, with one line per product
     */
    private String buildRemovalMsg(List<Product> insufficientProducts){
        StringBuilder msg = new StringBuilder("Removed from your trolley due to insufficient stock:\n");
        for(Product p : insufficientProducts){
            msg.append(String.format("\u2022 %s, %s (Only %d available, %d requested)\n",
                    p.getProductId(), p.getProductDescription(), p.getStockQuantity(), p.getOrderedQuantity()));
        }
        return msg.toString();
    }

    /**
     * Closes the stock shortage pop-up if a notifier has been set.
     * The notifier itself ignores the call when its window is not open.
     */
    private void closeNotifier(){
        if(removeProductNotifier != null){
            removeProductNotifier.closeNotifierWindow();
        }
    }

    /**
     * Groups products by their productId to optimize database queries and updates.
     * By grouping products, we can check the stock for a given `productId` once, rather than repeatedly
     */
    private ArrayList<Product> groupProductsById(ArrayList<Product> proList) {
        Map<String, Product> grouped = new HashMap<>();
        for (Product p : proList) {
            String id = p.getProductId();
            if (grouped.containsKey(id)) {
                Product existing = grouped.get(id);
                existing.setOrderedQuantity(existing.getOrderedQuantity() + p.getOrderedQuantity());
            } else {
                // Make a shallow copy to avoid modifying the original
                grouped.put(id,new Product(p.getProductId(),p.getProductDescription(),
                        p.getProductImageName(),p.getUnitPrice(),p.getOrderedQuantity(),p.getStockQuantity()));
            }
        }
        return new ArrayList<>(grouped.values());
    }

    /**
     * Cancels the current trolley: empties it and closes any open stock shortage pop-up.
     */
    void cancel(){
        closeNotifier();
        trolley.clear();
        trolleyContentsText ="";
        updateView();
    }
    /**
     * Signs the customer out and clears everything they could see: the trolley, search,
     * receipt and any stock shortage pop-up, so the next customer starts fresh.
     */
    public void logout(){
        session.signOut();
        clearSearch();
        searchResultProductText = "No product has been searched yet";
        receiptContentsText ="";
        cancel(); // empties the trolley, closes the pop-up and updates the view
    }
    void closeReceipt(){
        receiptContentsText ="";
    }

    // Clears the search results and the selected product.
    private void clearSearch(){
        searchResults.clear();
        selectedProduct = null;
    }

    void updateView() {
        if(selectedProduct != null){
            searchResultImageName = selectedProduct.getProductImageName();
            String relativeImageUrl = StorageLocation.imageFolder + searchResultImageName; //relative file path, eg images/0001.jpg
            // Get the full absolute path to the image
            Path imageFullPath = Paths.get(relativeImageUrl).toAbsolutePath();
            searchResultImageName = imageFullPath.toUri().toString(); //get the image full Uri then convert to String
            System.out.println("Image absolute path: " + imageFullPath); // Debugging to ensure path is correct
        }
        else{
            searchResultImageName = "imageHolder.jpg";
        }
        cusView.update(searchResultImageName, searchResultProductText,
                List.copyOf(searchResults), selectedProduct, trolleyContentsText, receiptContentsText);
        onUpdated.run();
    }
     // extra notes:
     //Path.toUri(): Converts a Path object (a file or a directory path) to a URI object.
     //File.toURI(): Converts a File object (a file on the filesystem) to a URI object

    /** Returns how many items are in the trolley, counting every unit: 2 TVs and 1 USB drive is 3. */
    public int getItemCount() {
        return trolley.getProducts().stream().mapToInt(Product::getOrderedQuantity).sum();
    }

    //for test
    public Trolley getTrolley() {
        return trolley;
    }

    //for test
    List<Product> getSearchResults() {
        return List.copyOf(searchResults);
    }

    //for test
    Product getSelectedProduct() {
        return selectedProduct;
    }

    //for test
    String getSearchResultProductText() {
        return searchResultProductText;
    }
}
