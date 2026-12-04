package theater.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;
import java.time.Instant;
import org.junit.jupiter.api.Test;

/** The value object behind every hold. Half-open: [start, end). */
class TimeWindowTest {

    private static final Instant T0 = Instant.parse("2026-12-05T12:00:00Z");

    @Test
    void containsItsStartButNotItsEnd() {
        TimeWindow window = TimeWindow.lasting(T0, Duration.ofMinutes(15));

        assertTrue(window.contains(T0));
        assertFalse(window.contains(T0.plus(Duration.ofMinutes(15))));
    }

    @Test
    void windowsThatOnlyTouchDoNotOverlap() {
        TimeWindow first = TimeWindow.lasting(T0, Duration.ofMinutes(15));
        TimeWindow next = TimeWindow.lasting(T0.plus(Duration.ofMinutes(15)), Duration.ofMinutes(15));

        assertFalse(first.overlaps(next));
        assertFalse(next.overlaps(first));
    }

    @Test
    void windowsThatShareOneMinuteOverlap() {
        TimeWindow first = TimeWindow.lasting(T0, Duration.ofMinutes(15));
        TimeWindow late = TimeWindow.lasting(T0.plus(Duration.ofMinutes(14)), Duration.ofMinutes(15));

        assertTrue(first.overlaps(late));
    }

    @Test
    void equalOrReversedEndsAreRejected() {
        assertThrows(IllegalArgumentException.class, () -> TimeWindow.of(T0, T0));
        assertThrows(IllegalArgumentException.class, () -> TimeWindow.of(T0, T0.minusSeconds(1)));
    }

    @Test
    void reportsItsLength() {
        assertEquals(Duration.ofMinutes(30), TimeWindow.lasting(T0, Duration.ofMinutes(30)).length());
    }
}
