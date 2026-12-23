import org.testng.*; import org.testng.annotations.*; import java.util.*;
public class methodRetry { Object a(ITestNGMethod m) { return m.getRetryAnalyzer(); } }
