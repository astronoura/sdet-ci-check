package framework.waits;

import java.time.Duration;

/** Pauses the current thread. Tests pass a mock, so they never really wait. */
@FunctionalInterface
public interface Sleeper {
    void sleep(Duration duration) throws InterruptedException;

    Sleeper REAL = Thread::sleep;
}
