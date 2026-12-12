package framework.report;

import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

import java.io.IOException;
import java.util.List;

/** Tells the team how a run went. A failed message never fails the run. */
public final class RunNotifier {
    private static final Logger LOG = LoggerFactory.getLogger(RunNotifier.class);
    static final int MAX_NAMES = 5;

    private final MessageSender sender;
    private final boolean onlyOnFailure;

    public RunNotifier(MessageSender sender, boolean onlyOnFailure) {
        this.sender = sender;
        this.onlyOnFailure = onlyOnFailure;
    }

    public void report(RunSummary summary) {
        if (onlyOnFailure && summary.ok()) return;
        try {
            sender.send(text(summary));
        } catch (IOException e) {
            LOG.warn("Could not send the run summary: {}", e.getMessage());
        }
    }

    static String text(RunSummary s) {
        StringBuilder text = new StringBuilder()
                .append(s.ok() ? "PASSED " : "FAILED ").append(s.suite()).append(": ")
                .append(s.passed()).append(" passed, ").append(s.failed()).append(" failed, ")
                .append(s.skipped()).append(" skipped");
        List<String> names = s.failedTests();
        for (int i = 0; i < Math.min(names.size(), MAX_NAMES); i++) text.append("\n- ").append(names.get(i));
        if (names.size() > MAX_NAMES) text.append("\n- and ").append(names.size() - MAX_NAMES).append(" more");
        return text.toString();
    }
}
