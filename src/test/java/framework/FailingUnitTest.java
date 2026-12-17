package framework;

import org.testng.Assert;
import org.testng.annotations.Test;

public class FailingUnitTest {
    @Test(groups = "unit")
    public void totalIsRight() {
        Assert.assertEquals(54.0, 60.0, "cart total");
    }

    @Test(groups = "unit")
    public void readsTheName() {
        String name = null;
        Assert.assertTrue(name.isBlank());
    }
}
