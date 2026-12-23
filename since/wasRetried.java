import org.testng.*; import org.testng.annotations.*; import java.util.*;
public class wasRetried { boolean a(ITestResult r) { return r.wasRetried(); } }
