import java.lang.reflect.*; import org.testng.*; import org.testng.annotations.*;
public class T2 implements IAnnotationTransformer { public void transform(ITestAnnotation a, Class c, Constructor k, Method m) { a.setRetryAnalyzer(Retry.class); } }
