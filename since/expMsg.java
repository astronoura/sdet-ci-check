import org.testng.*; import org.testng.annotations.*; import java.util.*;
public class expMsg { @Test(expectedExceptions = RuntimeException.class, expectedExceptionsMessageRegExp = ".*") public void a() {} }
