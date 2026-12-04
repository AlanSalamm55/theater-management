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
import theater.domain.PatronId;
import theater.domain.SeatState;
import theater.domain.UnknownPerformanceException;
import theater.support.Fixture;

/** AQ-01 to AQ-05 from docs/milestone-1/03-backlog-and-acceptance.md, in the same order. */
class AvailabilityQueryTest {

    private static final PatronId RAWA = PatronId.of("P100");
    private static final PatronId DANA = PatronId.of("P200");

    @Test
    void aq01_withNoHoldsEverySeatIsFree() {
        Fixture f = new Fixture();

        List<?> free = f.service.freeSeats(HAMLET);

        assertEquals(50, free.size());
    }

    @Test
    void aq02_aSeatHeldBySomeoneElseIsNotFree() {
        Fixture f = new Fixture();
        f.service.hold(HAMLET, List.of(seat("C5")), RAWA);

        List<?> free = f.service.freeSeats(HAMLET);

        assertFalse(free.contains(seat("C5")));
        assertEquals(49, free.size());
        assertEquals(SeatState.HELD, f.service.seatMap(HAMLET).get(seat("C5")));
    }

    @Test
    void aq03_aSeatIsFreeAgainAtTheExactInstantItsHoldEnds() {
        Fixture f = new Fixture();
        f.service.hold(HAMLET, List.of(seat("C5")), RAWA);

        f.clock.advanceBy(Duration.ofMinutes(15).minusSeconds(1));
        assertFalse(f.service.freeSeats(HAMLET).contains(seat("C5")));
        f.clock.advanceBy(Duration.ofSeconds(1));

        assertTrue(f.service.freeSeats(HAMLET).contains(seat("C5")));
        f.service.hold(HAMLET, List.of(seat("C5")), DANA);             // and it can be taken
    }

    @Test
    void aq04_aHoldOnOneSeatOrPerformanceLeavesTheOthersFree() {
        Fixture f = new Fixture();
        f.service.hold(HAMLET, List.of(seat("C5")), RAWA);

        assertTrue(f.service.freeSeats(HAMLET).contains(seat("C6")));
        assertTrue(f.service.freeSeats(MACBETH).contains(seat("C5")));
    }

    @Test
    void aq05_askingAboutAnUnknownPerformanceIsAnErrorNotAnEmptyList() {
        Fixture f = new Fixture();

        assertThrows(UnknownPerformanceException.class,
                () -> f.service.freeSeats(theater.domain.PerformanceId.of("NOPE")));
    }

    @Test
    void askingChangesNothing() {
        Fixture f = new Fixture();
        f.service.hold(HAMLET, List.of(seat("C5")), RAWA);
        f.clock.advanceBy(Duration.ofHours(1));

        f.service.freeSeats(HAMLET);

        assertEquals(1, f.service.holds().size(), "a lapsed hold is not deleted by a query");
    }
}
