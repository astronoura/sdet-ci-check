import org.testng.annotations.*; import java.util.*;
public class PIterObj { @DataProvider public Iterator<String> rows() { return Arrays.asList("a", "b").iterator(); } @Test(dataProvider = "rows") public void t(String s) { System.out.println("  got " + s); } }
