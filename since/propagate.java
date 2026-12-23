import org.testng.*; import org.testng.annotations.*; import java.util.*;
public class propagate { @DataProvider(propagateFailureAsTestFailure = true) public Object[][] a() { return null; } }
