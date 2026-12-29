package ci553.happyshop.storageAccess;

import ci553.happyshop.catalogue.Product;

import java.util.List;

/**
 * The contract for reading and saving wishlists. Every method is given a username,
 * so one customer's wishlist can never be mixed up with another's.
 *
 * Kept separate from AccountRW (Interface Segregation Principle): signing in does not need
 * wishlists, and the wishlist does not need password hashes.
 *
 * Every method throws AccountStorageException if the storage itself fails.
 */
public interface WishlistRW {

    /**
     * Finds the products in a customer's wishlist, with their current prices and stock.
     *
     * @param username the customer
     * @return the products in ID order; empty if there are none
     */
    List<Product> findByUsername(String username);

    /**
     * Adds a product to a customer's wishlist.
     *
     * @param username  the customer
     * @param productId the product to add
     * @return true if added; false if it was already there (nothing is changed)
     */
    boolean add(String username, String productId);

    /**
     * Removes a product from a customer's wishlist.
     *
     * @param username  the customer
     * @param productId the product to remove
     * @return true if removed; false if it was not there
     */
    boolean remove(String username, String productId);
}
