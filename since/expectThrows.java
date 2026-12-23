import org.testng.*; import org.testng.annotations.*; import java.util.*;
public class expectThrows { void a() { Exception e = Assert.expectThrows(IllegalStateException.class, () -> { throw new IllegalStateException(); }); } }
