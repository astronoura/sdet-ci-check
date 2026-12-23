import org.testng.*; import org.testng.annotations.*; import java.util.*;
public class sequential { @Test(sequential = true) public void a() {} }
