import org.testng.*;
public class Retry implements IRetryAnalyzer { int n = 0; public boolean retry(ITestResult r) { return n++ < 2; } }
