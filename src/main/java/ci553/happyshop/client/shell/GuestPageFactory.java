package ci553.happyshop.client.shell;

import java.util.Set;

/** Creates the pages for someone who has not signed in: they can shop and check out, or sign in. */
public class GuestPageFactory extends PageFactory {
    private final PageBuilder shopPages;

    /**
     * @param shopPages builds the shop pages. Guests have no staff builder at all.
     */
    public GuestPageFactory(PageBuilder shopPages) {
        super(Set.of(Page.LOGIN, Page.SHOP, Page.TROLLEY, Page.RECEIPT));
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
        return "Please sign in to open that page.";
    }
}
