package theater;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/** US-03 and US-04: holding seats for a patron, and confirming the hold into a booking. */
class HoldAndConfirmTest {

    private static final Instant NOON = Instant.parse("2026-12-05T12:00:00Z");
    private static final PerformanceId TONIGHT = PerformanceId.of("HAMLET-05DEC");

    private MutableClock clock;
    private BoxOffice boxOffice;

    @BeforeEach
    void openTonight() {
        clock = new MutableClock(NOON);
        boxOffice = new BoxOffice(clock, HoldPolicy.houseDefault());
        boxOffice.openPerformance(new Performance(
                TONIGHT,
                "Hamlet",
                Instant.parse("2026-12-05T19:00:00Z"),
                Instant.parse("2026-12-05T21:30:00Z"),
                BoxOffice.plan(new String[] {"A", "B"}, 5)));
    }

    @Test
    @DisplayName("a live hold stops another patron taking the same seat")
    void aLiveHoldBlocksAnotherPatron() {
        boxOffice.hold(TONIGHT, List.of(SeatId.of("A", 1)), "Rawa");

        assertThrows(SeatUnavailableException.class,
                () -> boxOffice.hold(TONIGHT, List.of(SeatId.of("A", 1)), "Dana"));
        assertEquals(1, boxOffice.holds().size(), "the refused request created no second hold");
    }

    @Test
    @DisplayName("confirming a live hold produces a booking and ends the hold")
    void confirmingAHoldProducesABooking() {
        SeatHold hold = boxOffice.hold(TONIGHT, List.of(SeatId.of("A", 1), SeatId.of("A", 2)), "Rawa");

        Booking booking = boxOffice.confirm(hold.id());

        assertEquals(List.of(SeatId.of("A", 1), SeatId.of("A", 2)), booking.seats());
        assertEquals("Rawa", booking.patron());
        assertTrue(boxOffice.holds().isEmpty(), "the hold became a booking");
        assertEquals(1, boxOffice.bookings().size());
    }

    @Test
    @DisplayName("a lapsed hold cannot be confirmed")
    void aLapsedHoldCannotBeConfirmed() {
        SeatHold hold = boxOffice.hold(TONIGHT, List.of(SeatId.of("A", 1)), "Rawa");
        clock.advanceBy(Duration.ofMinutes(16));

        assertThrows(HoldNotLiveException.class, () -> boxOffice.confirm(hold.id()));
        assertTrue(boxOffice.bookings().isEmpty(), "nothing was sold");
        assertTrue(boxOffice.freeSeats(TONIGHT).contains(SeatId.of("A", 1)), "the seat is back on sale");
    }

    @Test
    @DisplayName("a patron may not hold more seats than the house allows")
    void theHouseLimitIsEnforced() {
        boxOffice.hold(TONIGHT, BoxOffice.plan(new String[] {"A"}, 5), "Rawa");

        PolicyViolationException refused = assertThrows(PolicyViolationException.class,
                () -> boxOffice.hold(TONIGHT, List.of(SeatId.of("B", 1), SeatId.of("B", 2)), "Rawa"));

        assertTrue(refused.getMessage().contains("6"), "the message states the limit");
        assertEquals(1, boxOffice.holds().size());
    }

    @Test
    @DisplayName("cancelling a booking returns its seats to sale")
    void cancellingReturnsSeats() {
        SeatHold hold = boxOffice.hold(TONIGHT, List.of(SeatId.of("A", 1)), "Rawa");
        Booking booking = boxOffice.confirm(hold.id());

        boxOffice.cancel(booking.id());

        assertTrue(boxOffice.freeSeats(TONIGHT).contains(SeatId.of("A", 1)));
        assertTrue(boxOffice.bookings().isEmpty());
    }
}
