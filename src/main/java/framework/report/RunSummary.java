package framework.report;

import java.util.List;

public record RunSummary(String suite, int passed, int failed, int skipped, List<String> failedTests) {
    public RunSummary {
        failedTests = List.copyOf(failedTests);
    }

    public boolean ok() {
        return failed == 0;
    }
}
