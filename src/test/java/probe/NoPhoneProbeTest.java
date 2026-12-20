package probe;

import org.testng.annotations.Test;

public class NoPhoneProbeTest extends Probe {
    @Test
    public void noPhone() {
        step("session with no phone", () -> start(base()));
    }
}
