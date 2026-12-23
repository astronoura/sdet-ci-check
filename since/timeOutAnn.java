import org.testng.*; import org.testng.annotations.*; import java.util.*;
public class timeOutAnn { @Test(timeOut = 100, invocationCount = 2, threadPoolSize = 2) public void a() {} }
