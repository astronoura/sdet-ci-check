import org.testng.annotations.*; import java.util.stream.*;
public class PStream { @DataProvider public Stream<Object[]> rows() { return Stream.of(new Object[] {"a"}, new Object[] {"b"}); } @Test(dataProvider = "rows") public void t(String s) { System.out.println("  got " + s); } }
