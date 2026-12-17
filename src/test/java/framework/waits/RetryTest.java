package framework.waits;


import org.junit.jupiter.api.Tag;
import framework.FrameworkException;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.mockito.InOrder;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.Duration;
import java.util.function.Supplier;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@Tag("unit")
class RetryTest {
    private static final Duration PAUSE = Duration.ofMillis(500);

    @Mock
    private Sleeper sleeper;
    @Mock
    private Supplier<String> status;
    private Retry retry;

    @BeforeEach
    void setUp() {
        retry = new Retry(sleeper);
    }

    @Test
    void returnsAtOnceWhenDone() throws Exception {
        when(status.get()).thenReturn("PAID");

        assertEquals("PAID", retry.until(status, "PAID"::equals, 3, PAUSE));
        verifyNoInteractions(sleeper);
    }

    @Test
    void triesAgainUntilDone() throws Exception {
        when(status.get()).thenReturn("PENDING", "PENDING", "PAID");

        assertEquals("PAID", retry.until(status, "PAID"::equals, 5, PAUSE));
        verify(status, times(3)).get();
        verify(sleeper, times(2)).sleep(PAUSE);
    }

    @Test
    void givesUpWithTheLastValue() throws Exception {
        when(status.get()).thenReturn("PENDING");

        FrameworkException e = assertThrows(FrameworkException.class,
                () -> retry.until(status, "PAID"::equals, 3, PAUSE));
        assertEquals("Not done after 3 attempts. Last value: PENDING", e.getMessage());
        verify(sleeper, times(2)).sleep(PAUSE);   // no pause after the last try
    }

    @Test
    void anErrorCountsAsNotDoneYet() {
        when(status.get()).thenThrow(new IllegalStateException("503 Service Unavailable")).thenReturn("PAID");

        assertEquals("PAID", retry.until(status, "PAID"::equals, 3, PAUSE));
    }

    @Test
    void theLastErrorIsTheCause() {
        IllegalStateException unavailable = new IllegalStateException("503 Service Unavailable");
        when(status.get()).thenThrow(unavailable);

        FrameworkException e = assertThrows(FrameworkException.class,
                () -> retry.until(status, "PAID"::equals, 2, PAUSE));
        assertAll(
                () -> assertEquals("Not done after 2 attempts. Last error: 503 Service Unavailable", e.getMessage()),
                () -> assertSame(unavailable, e.getCause()));
    }

    @ParameterizedTest
    @ValueSource(ints = {0, -1})
    void rejectsFewerThanOneAttempt(int attempts) {
        assertThrows(IllegalArgumentException.class, () -> retry.until(status, "PAID"::equals, attempts, PAUSE));
        verifyNoInteractions(status, sleeper);
    }

    @Test
    void checksThenPausesThenChecks() throws Exception {
        when(status.get()).thenReturn("PENDING", "PAID");

        retry.until(status, "PAID"::equals, 3, PAUSE);
        InOrder order = inOrder(status, sleeper);
        order.verify(status).get();
        order.verify(sleeper).sleep(PAUSE);
        order.verify(status).get();
    }

    @Test
    void keepsTheInterruptFlag() throws Exception {
        when(status.get()).thenReturn("PENDING");
        doThrow(new InterruptedException()).when(sleeper).sleep(any());

        assertThrows(FrameworkException.class, () -> retry.until(status, "PAID"::equals, 3, PAUSE));
        assertTrue(Thread.interrupted(), "the thread should still be marked as interrupted");
    }
}
