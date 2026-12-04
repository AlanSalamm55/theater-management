package theater;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * Encapsulation: what the box office hands out must not be a way into its own state.
 * A caller who clears a returned list must not thereby cancel a booking.
 */
class SnapshotSafetyTest {

    private static final PerformanceId TONIGHT = PerformanceId.of("HAMLET-05DEC");

    private BoxOffice boxOffice;

    @BeforeEach
    void openTonight() {
        boxOffice = new BoxOffice(new MutableClock(Instant.parse("2026-12-05T12:00:00Z")),
                HoldPolicy.houseDefault());
        boxOffice.openPerformance(new Performance(
                TONIGHT,
                "Hamlet",
                Instant.parse("2026-12-05T19:00:00Z"),
                Instant.parse("2026-12-05T21:30:00Z"),
                BoxOffice.plan(new String[] {"A"}, 5)));
    }

    @Test
    @DisplayName("the holds snapshot cannot be modified")
    void holdsSnapshotIsUnmodifiable() {
        boxOffice.hold(TONIGHT, List.of(SeatId.of("A", 1)), "Rawa");
        List<SeatHold> snapshot = boxOffice.holds();

        assertThrows(UnsupportedOperationException.class, snapshot::clear);
        assertEquals(1, boxOffice.holds().size(), "the box office still has its hold");
    }

    @Test
    @DisplayName("the seating plan snapshot cannot be modified")
    void seatsSnapshotIsUnmodifiable() {
        List<SeatId> free = boxOffice.freeSeats(TONIGHT);

        assertThrows(UnsupportedOperationException.class, free::clear);
        assertEquals(5, boxOffice.freeSeats(TONIGHT).size());
    }
}
