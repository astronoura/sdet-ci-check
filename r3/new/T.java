import java.lang.reflect.*; import org.testng.*; import org.testng.annotations.*;
public class T implements IAnnotationTransformer { public void transform(ITestAnnotation a, Class c, Constructor k, Method m) { System.out.println("  analyzer " + a.getRetryAnalyzerClass()); if (a.getRetryAnalyzerClass() == null) a.setRetryAnalyzer(Retry.class); } }
