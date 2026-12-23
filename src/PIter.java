import org.testng.annotations.*; import java.util.*;
public class PIter { @DataProvider public Iterator<Object[]> rows() { return Arrays.asList(new Object[] {"a"}, new Object[] {"b"}).iterator(); } @Test(dataProvider = "rows") public void t(String s) { System.out.println("  got " + s); } }
