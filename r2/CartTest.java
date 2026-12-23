import org.testng.annotations.*;
public class CartTest { @Test(dependsOnMethods = "LoginTest.login") public void cart() { System.out.println("  cart ran"); } }
