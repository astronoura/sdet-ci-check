import org.testng.*; import org.testng.annotations.*; import java.util.*;
public class dpFailure implements IDataProviderListener { public void onDataProviderFailure(ITestNGMethod m, ITestContext c, RuntimeException t) {} }
