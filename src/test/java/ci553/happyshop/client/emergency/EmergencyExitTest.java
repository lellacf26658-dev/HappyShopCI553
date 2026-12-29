package ci553.happyshop.client.emergency;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertSame;

/** Tests that {@link EmergencyExit} is still a singleton, and can now be used without its window. */
class EmergencyExitTest {

    /** JavaFX is not running in this test, so creating a window here would fail. */
    @Test
    void getEmergencyExit_returnsSameInstanceWithoutOpeningWindow() {
        assertSame(EmergencyExit.getEmergencyExit(), EmergencyExit.getEmergencyExit());
    }
}
