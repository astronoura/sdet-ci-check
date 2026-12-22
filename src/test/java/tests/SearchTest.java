package tests;
import static org.testng.Assert.*; import org.testng.annotations.Test; import pages.SearchPage;
public class SearchTest extends BaseTest {
  @Test(groups="smoke") public void findsProductsByName(){ var n=new SearchPage(driver()).searchFor("ipod").names(); assertFalse(n.isEmpty(),"no products"); for(String s:n) assertTrue(s.contains("iPod"),"Not an iPod: "+s); }
  @Test public void saysWhenNothingMatches(){ var p=new SearchPage(driver()).searchFor("zzzz"); assertTrue(p.message().contains("There is no product that matches the search criteria."),p.message()); assertEquals(p.names().size(),0); }
  @Test public void sortsByPrice(){ var p=new SearchPage(driver()).searchFor("ipod").sortBy("Price (Low > High)").prices(); assertTrue(p.size()>1); assertEquals(p,p.stream().sorted().toList()); } }
