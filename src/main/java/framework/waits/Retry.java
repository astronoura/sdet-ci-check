package framework.waits;

import framework.FrameworkException;

import java.time.Duration;
import java.util.function.Predicate;
import java.util.function.Supplier;

/** Asks again until the answer is good: for checks that become true a little later, like an order's status. */
public final class Retry {
    private final Sleeper sleeper;

    public Retry(Sleeper sleeper) {
        this.sleeper = sleeper;
    }

    public static Retry withRealSleep() {
        return new Retry(Sleeper.REAL);
    }

    public <T> T until(Supplier<T> check, Predicate<T> done, int attempts, Duration pause) {
        if (attempts < 1) throw new IllegalArgumentException("attempts must be at least 1, not " + attempts);
        T last = null;
        RuntimeException lastError = null;
        for (int attempt = 1; attempt <= attempts; attempt++) {
            try {
                last = check.get();
                lastError = null;
                if (done.test(last)) return last;
            } catch (RuntimeException e) {
                lastError = e;
            }
            if (attempt < attempts) pause(pause);
        }
        String what = lastError != null ? "error: " + lastError.getMessage() : "value: " + last;
        throw new FrameworkException("Not done after " + attempts + " attempts. Last " + what, lastError);
    }

    private void pause(Duration pause) {
        try {
            sleeper.sleep(pause);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            throw new FrameworkException("Interrupted while waiting to try again", e);
        }
    }
}
