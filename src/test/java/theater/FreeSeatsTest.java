package theater;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Duration;
import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

/**
 * US-02: the seats a clerk can offer for a performance.
 *
 * One test per acceptance example in docs/BACKLOG.md. Each test is Arrange, Act,
 * Assert, and each asserts what must not have changed as well as what was returned.
 */
class FreeSeatsTest {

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
    @DisplayName("AC-1 booked and held seats are not offered")
    void bookedAndHeldSeatsAreNotFree() {
        // Arrange: A1 and A2 sold, A3 held and still live.
        SeatHold sold = boxOffice.hold(TONIGHT, List.of(SeatId.of("A", 1), SeatId.of("A", 2)), "Dana");
        boxOffice.confirm(sold.id());
        boxOffice.hold(TONIGHT, List.of(SeatId.of("A", 3)), "Rawa");

        // Act
        List<SeatId> free = boxOffice.freeSeats(TONIGHT);

        // Assert
        assertEquals(7, free.size(), "ten seats, three taken");
        assertFalse(free.contains(SeatId.of("A", 1)));
        assertFalse(free.contains(SeatId.of("A", 2)));
        assertFalse(free.contains(SeatId.of("A", 3)));
        assertEquals(1, boxOffice.bookings().size(), "the question changed no booking");
        assertEquals(1, boxOffice.holds().size(), "the question changed no hold");
    }

    @Test
    @DisplayName("AC-2 a seat is free again at the exact instant its hold expires")
    void seatIsFreeAtTheInstantTheHoldExpires() {
        // Arrange: a hold taken at noon, lasting fifteen minutes.
        boxOffice.hold(TONIGHT, List.of(SeatId.of("A", 3)), "Rawa");

        // Act: the clock reaches the expiry instant exactly.
        clock.advanceBy(Duration.ofMinutes(15));
        List<SeatId> free = boxOffice.freeSeats(TONIGHT);

        // Assert: half-open, so the hold no longer blocks the seat.
        assertTrue(free.contains(SeatId.of("A", 3)), "the hold ended at this instant");
        assertEquals(1, boxOffice.holds().size(), "the lapsed hold was not deleted by a question");
    }

    @Test
    @DisplayName("AC-3 a seat out of service is never offered")
    void seatOutOfServiceIsNotFree() {
        // Arrange
        boxOffice.takeOutOfService(TONIGHT, SeatId.of("B", 3));

        // Act
        List<SeatId> free = boxOffice.freeSeats(TONIGHT);

        // Assert
        assertFalse(free.contains(SeatId.of("B", 3)));
        assertEquals(9, free.size(), "the damaged seat is excluded from the count");
    }

    @Test
    @DisplayName("AC-4 an unknown performance is refused and creates nothing")
    void unknownPerformanceIsRefused() {
        // Act, Assert
        assertThrows(UnknownPerformanceException.class,
                () -> boxOffice.freeSeats(PerformanceId.of("NO-SUCH-SHOW")));

        // Assert: nothing was created by the attempt.
        assertTrue(boxOffice.holds().isEmpty());
        assertTrue(boxOffice.bookings().isEmpty());
    }

    @Test
    @DisplayName("AC-5 asking twice gives the same answer and creates nothing")
    void askingIsNotACommand() {
        // Act
        List<SeatId> first = boxOffice.freeSeats(TONIGHT);
        List<SeatId> second = boxOffice.freeSeats(TONIGHT);

        // Assert
        assertEquals(first, second);
        assertTrue(boxOffice.holds().isEmpty(), "a question created no hold");
        assertTrue(boxOffice.bookings().isEmpty(), "a question created no booking");
    }
}
