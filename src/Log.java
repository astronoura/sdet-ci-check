import org.testng.*;
public class Log extends TestListenerAdapter {
  static void p(String s, ITestResult r) { System.out.println("  EVENT " + s + " " + r.getName() + java.util.Arrays.toString(r.getParameters()) + " status=" + r.getStatus() + (r.getThrowable() == null ? "" : " " + r.getThrowable().getClass().getSimpleName())); }
  @Override public void onTestStart(ITestResult r) { p("start", r); }
  @Override public void onTestSuccess(ITestResult r) { p("success", r); }
  @Override public void onTestFailure(ITestResult r) { p("failure", r); }
  @Override public void onTestSkipped(ITestResult r) { p("skipped", r); }
}
