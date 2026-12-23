import org.testng.annotations.*;
public class POne { @DataProvider public Object[] rows() { return new Object[] {"a", "b"}; } @Test(dataProvider = "rows") public void t(String s) { System.out.println("  got " + s); } }
