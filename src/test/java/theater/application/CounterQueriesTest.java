package theater.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static theater.support.Fixture.HAMLET;
import static theater.support.Fixture.MACBETH;
import static theater.support.Fixture.seat;

import java.time.Duration;
import java.util.List;
import org.junit.jupiter.api.Test;
import theater.domain.BookingStatus;
import theater.domain.PatronCategory;
import theater.domain.PatronId;
import theater.domain.SeatState;
import theater.domain.SeatUnavailableException;
import theater.support.Fixture;

/** What the counter window asks: one-step sale, who has a seat, who a customer is. */
class CounterQueriesTest {

    private static final PatronId RAWA = PatronId.of("P100");
    private static final PatronId DANA = PatronId.of("P200");

    @Test
    void sellHoldsAndConfirmsInOneStep() {
        Fixture f = new Fixture();

        ConfirmationResult result = f.service.sell(HAMLET, List.of(seat("C5"), seat("C6")), RAWA);

        assertEquals(BookingStatus.CONFIRMED, result.booking().status());
        assertEquals(SeatState.SOLD, f.service.seatMap(HAMLET).get(seat("C5")));
        assertTrue(f.service.holds().isEmpty(), "no hold left behind");
        assertEquals(1, f.spy.sent().size());
    }

    @Test
    void aRefusedSaleStoresNothing() {
        Fixture f = new Fixture();
        f.service.hold(HAMLET, List.of(seat("C6")), RAWA);

        assertThrows(SeatUnavailableException.class,
                () -> f.service.sell(HAMLET, List.of(seat("C5"), seat("C6")), DANA));

        assertTrue(f.service.bookings().isEmpty());
        assertEquals(1, f.service.holds().size());
    }

    @Test
    void bookingOnNamesTheBuyerAndForgetsThemAfterCancel() {
        Fixture f = new Fixture();
        var booking = f.service.sell(HAMLET, List.of(seat("C5")), RAWA).booking();

        assertEquals(RAWA, f.service.bookingOn(HAMLET, seat("C5")).orElseThrow().patron());
        assertTrue(f.service.bookingOn(MACBETH, seat("C5")).isEmpty(), "other performance");

        f.service.cancel(booking.id());

        assertTrue(f.service.bookingOn(HAMLET, seat("C5")).isEmpty());
    }

    @Test
    void liveHoldOnNamesTheHolderOnlyWhileTheHoldIsLive() {
        Fixture f = new Fixture();
        f.service.hold(HAMLET, List.of(seat("C5")), RAWA);

        assertEquals(RAWA, f.service.liveHoldOn(HAMLET, seat("C5")).orElseThrow().patron());

        f.clock.advanceBy(Duration.ofMinutes(15));

        assertTrue(f.service.liveHoldOn(HAMLET, seat("C5")).isEmpty());
    }

    @Test
    void patronLooksUpTheCustomerByCardNumber() {
        Fixture f = new Fixture();

        assertEquals("Dana Karim", f.service.patron(DANA).orElseThrow().name());
        assertEquals(PatronCategory.MEMBER, f.service.patron(DANA).orElseThrow().category());
        assertTrue(f.service.patron(PatronId.of("P400")).isEmpty(), "lapsed");
    }
}
