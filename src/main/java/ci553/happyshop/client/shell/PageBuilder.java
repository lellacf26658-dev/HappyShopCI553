package ci553.happyshop.client.shell;

/**
 * Creates a page by wiring up its Model, View and Controller.
 *
 * There are two builders, one for shop pages and one for staff pages, and only the
 * EmployeePageFactory is given the staff one. Tests pass fakes, so no window is needed.
 */
@FunctionalInterface
public interface PageBuilder {
    ShellPage build(Page page);
}
