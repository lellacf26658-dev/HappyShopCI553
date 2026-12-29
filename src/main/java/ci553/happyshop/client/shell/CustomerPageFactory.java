package ci553.happyshop.client.shell;

import java.util.Set;

/**
 * Creates the pages for a signed-in CUSTOMER: the shop and their own account.
 *
 * Not a subclass of GuestPageFactory, because a customer cannot do everything a guest can:
 * they are already signed in, so they have no login page (Liskov Substitution Principle).
 */
public class CustomerPageFactory extends PageFactory {
    private final PageBuilder shopPages;

    /**
     * @param shopPages builds the shop and account pages. Customers have no staff builder at all.
     */
    public CustomerPageFactory(PageBuilder shopPages) {
        super(Set.of(Page.SHOP, Page.TROLLEY, Page.RECEIPT, Page.ACCOUNT, Page.ORDERS, Page.WISHLIST));
        this.shopPages = shopPages;
    }

    /** {@inheritDoc} */
    @Override
    protected ShellPage createPage(Page page) {
        return shopPages.build(page);
    }

    /** {@inheritDoc} */
    @Override
    protected String refusalMessage() {
        return "Your account cannot open that page.";
    }
}
