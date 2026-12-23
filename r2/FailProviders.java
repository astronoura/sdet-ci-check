import java.lang.reflect.Method; import org.testng.*; import org.testng.annotations.*;
public class FailProviders implements IAnnotationTransformer { @Override public void transform(IDataProviderAnnotation a, Method m) { a.propagateFailureAsTestFailure(); } }
