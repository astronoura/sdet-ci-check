import org.testng.*; import org.testng.annotations.*; import java.util.*;
public class listContains { void a(List<String> l) { Assert.assertListContainsObject(l, "a", "m"); } }
