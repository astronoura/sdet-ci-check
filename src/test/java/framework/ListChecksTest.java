package framework;


import org.junit.jupiter.api.Tag;
import framework.checks.ListChecks;
import org.junit.jupiter.api.BeforeAll;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Nested;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.Timeout;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Random;
import java.util.stream.IntStream;
import java.util.stream.Stream;

import static org.junit.jupiter.api.Assertions.*;

@Tag("unit")
class ListChecksTest {

    @Test
    void duplicatesInFirstSeenOrder() {
        assertAll(
                () -> assertEquals(List.of("b", "a"), ListChecks.duplicates(List.of("b", "a", "b", "c", "a", "b"))),
                () -> assertEquals(List.of(), ListChecks.duplicates(List.of("a", "b"))),
                () -> assertEquals(List.of(), ListChecks.duplicates(List.of())));
    }

    static Stream<Arguments> pairs() {
        return Stream.of(
                Arguments.of(List.of(1, 2, 2), List.of(2, 1, 2), true),
                Arguments.of(List.of(1, 1, 2), List.of(1, 2, 2), false),
                Arguments.of(List.of(1, 2), List.of(1, 2, 2), false),
                Arguments.of(List.of(), List.of(), true));
    }

    @ParameterizedTest(name = "{0} and {1}: {2}")
    @MethodSource("pairs")
    void sameItemsCountsRepeats(List<Integer> a, List<Integer> b, boolean same) {
        assertEquals(same, ListChecks.sameItems(a, b));
    }

    @Test
    void missingCountsRepeats() {
        assertEquals(List.of("a", "b"), ListChecks.missing(List.of("a", "b", "b", "c"), List.of("b", "c", "d")));
        assertEquals(List.of("d"), ListChecks.missing(List.of("b", "c", "d"), List.of("a", "b", "b", "c")));
    }

    @Test
    void sortedChecks() {
        assertTrue(ListChecks.isSorted(List.of(1, 2, 2, 3), Comparator.naturalOrder()));
        assertFalse(ListChecks.isSorted(List.of(2, 1), Comparator.naturalOrder()));
        assertTrue(ListChecks.isSorted(List.<Integer>of(), Comparator.naturalOrder()));
    }

    @Nested
    @DisplayName("on 100,000 numbers")
    class Big {
        static List<Integer> a, b;

        @BeforeAll
        static void bigLists() {
            a = new ArrayList<>(IntStream.range(0, 100_000).boxed().toList());
            Collections.shuffle(a, new Random(1));
            b = new ArrayList<>(a);
            Collections.reverse(b);
        }

        @Test
        @Timeout(1)
        void sameItemsIsFast() {
            assertTrue(ListChecks.sameItems(a, b));
        }
    }
}
