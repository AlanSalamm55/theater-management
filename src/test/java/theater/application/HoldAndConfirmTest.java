package theater.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static theater.support.Fixture.HAMLET;
import static theater.support.Fixture.MACBETH;
import static theater.support.Fixture.seat;

import java.time.Duration;
import java.util.List;
import org.junit.jupiter.api.Test;
import theater.domain.Booking;
import theater.domain.BookingStatus;
import theater.domain.HoldNotLiveException;
import theater.domain.PatronId;
import theater.domain.PatronNotFoundException;
import theater.domain.PolicyViolationException;
import theater.domain.SeatHold;
import theater.domain.SeatState;
import theater.domain.SeatUnavailableException;
import theater.domain.UnknownSeatException;
import theater.domain.port.DirectoryException;
import theater.support.Fixture;

/** US-03 to US-08 through the service, with fakes for storage and a stub clock. */
class HoldAndConfirmTest {

    private static final PatronId RAWA = PatronId.of("P100");     // standard
    private static final PatronId DANA = PatronId.of("P200");     // member

    @Test
    void aHoldLastsAsLongAsThePatronsPolicySays() {
        Fixture f = new Fixture();

        SeatHold standard = f.service.hold(HAMLET, List.of(seat("A1")), RAWA);
        SeatHold member = f.service.hold(HAMLET, List.of(seat("A2")), DANA);

        assertEquals(Fixture.NOON.plus(Duration.ofMinutes(15)), standard.expiresAt());
        assertEquals(Fixture.NOON.plus(Duration.ofMinutes(30)), member.expiresAt());
    }

    @Test
    void aSeatCannotBeHeldTwice() {
        Fixture f = new Fixture();
        f.service.hold(HAMLET, List.of(seat("C5")), RAWA);

        assertThrows(SeatUnavailableException.class, () -> f.service.hold(HAMLET, List.of(seat("C5")), DANA));
    }

    @Test
    void aRefusedHoldTakesNoSeatsAtAll() {
        Fixture f = new Fixture();
        f.service.hold(HAMLET, List.of(seat("C6")), RAWA);

        assertThrows(SeatUnavailableException.class,
                () -> f.service.hold(HAMLET, List.of(seat("C5"), seat("C6")), DANA));

        assertTrue(f.service.freeSeats(HAMLET).contains(seat("C5")), "no partial hold");
    }

    @Test
    void anUnknownSeatIsRejected() {
        Fixture f = new Fixture();

        assertThrows(UnknownSeatException.class, () -> f.service.hold(HAMLET, List.of(seat("Z9")), RAWA));
    }

    @Test
    void theStandardLimitCountsHoldsAndBookingsTogether() {
        Fixture f = new Fixture();
        SeatHold first = f.service.hold(HAMLET, List.of(seat("A1"), seat("A2"), seat("A3")), RAWA);
        f.service.confirm(first.id());
        f.service.hold(HAMLET, List.of(seat("A4"), seat("A5"), seat("A6")), RAWA);

        assertThrows(PolicyViolationException.class, () -> f.service.hold(HAMLET, List.of(seat("A7")), RAWA));
        f.service.hold(MACBETH, List.of(seat("A7")), RAWA);                       // other show: fine
    }

    @Test
    void aLapsedPatronAndAnUnknownPatronAreBothNotFound() {
        Fixture f = new Fixture();

        assertThrows(PatronNotFoundException.class,
                () -> f.service.hold(HAMLET, List.of(seat("A1")), PatronId.of("P400")));
        assertThrows(PatronNotFoundException.class,
                () -> f.service.hold(HAMLET, List.of(seat("A1")), PatronId.of("P999")));
    }

    @Test
    void aRegistryOutageIsAFailureNotAMissingPatron() {
        Fixture f = new Fixture();
        f.registry.switchOff();

        assertThrows(DirectoryException.class, () -> f.service.hold(HAMLET, List.of(seat("A1")), RAWA));
        assertEquals(50, f.service.freeSeats(HAMLET).size());
    }

    @Test
    void confirmingALiveHoldSellsTheSeats() {
        Fixture f = new Fixture();
        SeatHold hold = f.service.hold(HAMLET, List.of(seat("C5")), RAWA);

        Booking booking = f.service.confirm(hold.id()).booking();

        assertEquals(BookingStatus.CONFIRMED, booking.status());
        assertEquals(SeatState.SOLD, f.service.seatMap(HAMLET).get(seat("C5")));
        assertTrue(f.service.holds().isEmpty());
    }

    @Test
    void aHoldCannotBeConfirmedAtTheInstantItExpires() {
        Fixture f = new Fixture();
        SeatHold hold = f.service.hold(HAMLET, List.of(seat("C5")), RAWA);
        f.clock.advanceBy(Duration.ofMinutes(15));

        assertThrows(HoldNotLiveException.class, () -> f.service.confirm(hold.id()));
        assertTrue(f.service.bookings().isEmpty());
    }

    @Test
    void cancellingBeforeCheckInFreesTheSeats() {
        Fixture f = new Fixture();
        Booking booking = f.service.confirm(f.service.hold(HAMLET, List.of(seat("C5")), RAWA).id()).booking();

        f.service.cancel(booking.id());

        assertTrue(f.service.freeSeats(HAMLET).contains(seat("C5")));
    }

    @Test
    void cancellingAfterCheckInIsRefusedAndTheSeatStaysSold() {
        Fixture f = new Fixture();
        Booking booking = f.service.confirm(f.service.hold(HAMLET, List.of(seat("C5")), RAWA).id()).booking();
        f.service.checkIn(booking.id());

        assertThrows(IllegalStateException.class, () -> f.service.cancel(booking.id()));

        assertEquals(SeatState.SOLD, f.service.seatMap(HAMLET).get(seat("C5")));
    }

    @Test
    void anOutOfServiceSeatIsNeverOffered() {
        Fixture f = new Fixture();

        f.service.takeOutOfService(HAMLET, seat("B2"));

        assertFalse(f.service.freeSeats(HAMLET).contains(seat("B2")));
        assertThrows(SeatUnavailableException.class, () -> f.service.hold(HAMLET, List.of(seat("B2")), RAWA));
    }

    @Test
    void liveHoldsLeaveOutLapsedOnes() {
        Fixture f = new Fixture();
        f.service.hold(HAMLET, List.of(seat("A1")), RAWA);                 // 15 min
        f.service.hold(HAMLET, List.of(seat("A2")), DANA);                 // 30 min
        f.clock.advanceBy(Duration.ofMinutes(20));

        assertEquals(1, f.service.liveHolds().size());
        assertEquals(2, f.service.holds().size());
    }

    @Test
    void snapshotsCannotBeChangedByCallers() {
        Fixture f = new Fixture();
        f.service.hold(HAMLET, List.of(seat("A1")), RAWA);

        assertThrows(UnsupportedOperationException.class, () -> f.service.holds().clear());
        assertThrows(UnsupportedOperationException.class, () -> f.service.bookings().clear());
    }
}
