package framework.report;


import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Captor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.io.IOException;
import java.util.List;
import java.util.stream.IntStream;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@Tag("unit")
class RunNotifierTest {
    private static final RunSummary FAILED = new RunSummary("smoke", 10, 2, 1,
            List.of("CartTest.twoProductsInAnyOrder", "SortTest.sortsTheFirstPage"));
    private static final RunSummary PASSED = new RunSummary("smoke", 12, 0, 0, List.of());

    @Mock
    private MessageSender sender;
    @Captor
    private ArgumentCaptor<String> text;

    @Test
    void sendsTheSummaryWithTheFailedTests() throws Exception {
        new RunNotifier(sender, true).report(FAILED);

        verify(sender).send(text.capture());
        assertEquals("""
                FAILED smoke: 10 passed, 2 failed, 1 skipped
                - CartTest.twoProductsInAnyOrder
                - SortTest.sortsTheFirstPage""", text.getValue());
    }

    @Test
    void listsFiveNamesThenACount() throws Exception {
        List<String> seven = IntStream.rangeClosed(1, 7).mapToObj(i -> "T" + i).toList();
        new RunNotifier(sender, false).report(new RunSummary("full", 0, 7, 0, seven));

        verify(sender).send(text.capture());
        assertTrue(text.getValue().endsWith("- T5\n- and 2 more"), text.getValue());
    }

    @Test
    void staysQuietWhenEverythingPassed() {
        new RunNotifier(sender, true).report(PASSED);

        verifyNoInteractions(sender);
    }

    @Test
    void reportsAPassedRunWhenAsked() throws Exception {
        new RunNotifier(sender, false).report(PASSED);

        verify(sender).send("PASSED smoke: 12 passed, 0 failed, 0 skipped");
    }

    @Test
    void aMessageThatFailsDoesNotFailTheRun() throws Exception {
        doThrow(new IOException("timed out")).when(sender).send(anyString());

        assertDoesNotThrow(() -> new RunNotifier(sender, false).report(FAILED));
        verify(sender).send(anyString());
    }
}
