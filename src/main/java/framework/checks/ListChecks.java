package framework.checks;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** Checks on lists that tests need, each in one pass. */
public final class ListChecks {
    private ListChecks() {
    }

    /** Items that appear more than once, each listed once, in the order they first appear. O(n). */
    public static <T> List<T> duplicates(List<T> items) {
        List<T> result = new ArrayList<>();
        counts(items).forEach((item, count) -> {
            if (count > 1) result.add(item);
        });
        return result;
    }

    /** The same items the same number of times, in any order. O(n + m). */
    public static <T> boolean sameItems(List<T> a, List<T> b) {
        return a.size() == b.size() && counts(a).equals(counts(b));
    }

    /** Items of expected that actual doesn't have (a repeat counts). O(n + m). */
    public static <T> List<T> missing(List<T> expected, List<T> actual) {
        Map<T, Integer> left = counts(actual);
        List<T> result = new ArrayList<>();
        for (T item : expected) {
            int count = left.getOrDefault(item, 0);
            if (count == 0) result.add(item);
            else left.put(item, count - 1);
        }
        return result;
    }

    /** Every item is in order with the one before it. O(n). */
    public static <T> boolean isSorted(List<T> items, Comparator<? super T> order) {
        for (int i = 1; i < items.size(); i++) {
            if (order.compare(items.get(i - 1), items.get(i)) > 0) return false;
        }
        return true;
    }

    private static <T> Map<T, Integer> counts(List<T> items) {
        Map<T, Integer> counts = new LinkedHashMap<>();
        for (T item : items) counts.merge(item, 1, Integer::sum);
        return counts;
    }

    /** The slow way, for the timing test only: O(n * m), and wrong about repeats. */
    public static <T> boolean sameItemsSlow(List<T> a, List<T> b) {
        return a.containsAll(b) && b.containsAll(a);
    }

    static <T> Map<T, Integer> countsForTest(List<T> items) {
        return new HashMap<>(counts(items));
    }
}
