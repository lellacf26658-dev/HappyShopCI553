package ci553.happyshop.client.shell;

import java.util.ArrayList;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

import static org.mockito.Mockito.*;

/** Test helper: builds mock pages, and remembers which pages it was asked for. */
class FakePageBuilder implements PageBuilder {
    final List<Page> requested = new ArrayList<>();
    final Map<Page, ShellPage> latest = new EnumMap<>(Page.class);

    @Override
    public ShellPage build(Page page) {
        ShellPage shellPage = mock(ShellPage.class);
        when(shellPage.getLogoutProblem()).thenReturn(""); // a mock would return null
        requested.add(page);
        latest.put(page, shellPage);
        return shellPage;
    }
}
