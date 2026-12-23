import org.testng.*; import org.testng.annotations.*;
@Listeners({HOrder.A.class, HOrder.B.class}) public class HOrder {
  public static class A extends TestListenerAdapter { public void onTestStart(ITestResult r) { System.out.println("  A start"); } public void onTestSuccess(ITestResult r) { System.out.println("  A success"); } }
  public static class B extends TestListenerAdapter { public void onTestStart(ITestResult r) { System.out.println("  B start"); } public void onTestSuccess(ITestResult r) { System.out.println("  B success"); } }
  @Test public void one() {} }
