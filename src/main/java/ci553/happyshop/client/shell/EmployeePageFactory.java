package ci553.happyshop.client.shell;

import java.util.Set;

/** Creates the pages for a signed-in EMPLOYEE: everything a customer has, and the staff pages. */
public class EmployeePageFactory extends PageFactory {
    private final PageBuilder shopPages;
    private final PageBuilder staffPages;

    /**
     * @param shopPages  builds the shop and account pages
     * @param staffPages builds the warehouse, picker and order dashboard
     */
    public EmployeePageFactory(PageBuilder shopPages, PageBuilder staffPages) {
        super(Set.of(Page.SHOP, Page.TROLLEY, Page.RECEIPT, Page.ACCOUNT, Page.ORDERS, Page.WISHLIST,
                Page.WAREHOUSE, Page.PICKER, Page.ORDER_DASHBOARD));
        this.shopPages = shopPages;
        this.staffPages = staffPages;
    }

    /** {@inheritDoc} */
    @Override
    protected ShellPage createPage(Page page) {
        return switch (page) {
            case WAREHOUSE, PICKER, ORDER_DASHBOARD -> staffPages.build(page);
            default -> shopPages.build(page);
        };
    }

    /** {@inheritDoc} */
    @Override
    protected String refusalMessage() {
        return "Your account cannot open that page.";
    }
}
