package framework;

/** Thrown when the framework itself can't do its job: a missing file, a bad setting. */
public class FrameworkException extends RuntimeException {
    public FrameworkException(String message) {
        super(message);
    }

    public FrameworkException(String message, Throwable cause) {
        super(message, cause);
    }
}
