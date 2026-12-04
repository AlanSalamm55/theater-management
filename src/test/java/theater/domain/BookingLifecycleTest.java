package theater.domain;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.time.Instant;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

/**
 * State: every row of the transition table in docs/milestone-3/02-strategy-and-state-models.md.
 * 4 states x 3 actions = 12 rows. A refused action leaves the state as it was.
 */
class BookingLifecycleTest {

    private static final SeatId C5 = SeatId.of("C", 5);

    private static Booking bookingIn(BookingStatus status) {
        Booking booking = new Booking(new BookingId("B1"), PerformanceId.of("HAMLET-1218"), List.of(C5),
                PatronId.of("P100"), Instant.parse("2026-12-05T12:00:00Z"));
        switch (status) {
            case CONFIRMED -> { }
            case CHECKED_IN -> booking.checkIn();
            case COMPLETED -> { booking.checkIn(); booking.complete(); }
            case CANCELLED -> booking.cancel();
        }
        return booking;
    }

    private static void apply(Booking booking, String action) {
        switch (action) {
            case "checkIn" -> booking.checkIn();
            case "complete" -> booking.complete();
            case "cancel" -> booking.cancel();
            default -> throw new IllegalArgumentException(action);
        }
    }

    @ParameterizedTest(name = "{0} --{1}--> {2}")
    @CsvSource({
        "CONFIRMED,  checkIn,  CHECKED_IN",
        "CONFIRMED,  cancel,   CANCELLED",
        "CHECKED_IN, complete, COMPLETED",
    })
    void allowedTransitionsMoveToTheNextState(BookingStatus from, String action, BookingStatus to) {
        Booking booking = bookingIn(from);

        apply(booking, action);

        assertEquals(to, booking.status());
    }

    @ParameterizedTest(name = "{0} --{1}--> refused")
    @CsvSource({
        "CONFIRMED,  complete",
        "CHECKED_IN, checkIn",
        "CHECKED_IN, cancel",
        "COMPLETED,  checkIn",
        "COMPLETED,  complete",
        "COMPLETED,  cancel",
        "CANCELLED,  checkIn",
        "CANCELLED,  complete",
        "CANCELLED,  cancel",
    })
    void refusedTransitionsThrowAndLeaveTheStateUnchanged(BookingStatus from, String action) {
        Booking booking = bookingIn(from);

        IllegalStateException refused = assertThrows(IllegalStateException.class, () -> apply(booking, action));

        assertEquals(from, booking.status());
        assertTrue(refused.getMessage().contains(from.name()), refused.getMessage());
    }

    @Test
    void aCancelledBookingStopsCoveringItsSeats() {
        Booking booking = bookingIn(BookingStatus.CONFIRMED);

        booking.cancel();

        assertFalse(booking.covers(C5));
    }

    @Test
    void aCheckedInBookingStillCoversItsSeats() {
        Booking booking = bookingIn(BookingStatus.CHECKED_IN);

        assertTrue(booking.covers(C5));
    }
}
