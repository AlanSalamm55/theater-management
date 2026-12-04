package theater.application;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static theater.support.Fixture.HAMLET;
import static theater.support.Fixture.seat;

import java.time.LocalDate;
import java.util.List;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;
import theater.domain.FeatureDisabledException;
import theater.domain.InvalidNameException;
import theater.domain.Patron;
import theater.domain.PatronCategory;
import theater.domain.PolicyViolationException;
import theater.domain.SeatId;
import theater.domain.port.FeatureFlags;
import theater.domain.port.GroupApproval;
import theater.support.Fixture;

/** US-09: a patron added at the counter gets their own card and their type's privileges. */
class AddPatronTest {

    private static List<SeatId> rowOf(String row, int count) {
        return IntStream.rangeClosed(1, count).mapToObj(n -> seat(row + n)).toList();
    }

    @Test
    void aNewPatronGetsTheirOwnCardAndTheChosenType() {
        Fixture f = new Fixture();

        Patron sara = f.desk.addPatron("  Sara Ali ", PatronCategory.MEMBER);

        assertEquals("Sara Ali", sara.name());
        assertEquals("C1", sara.id().value());
        assertEquals(sara, f.service.patron(sara.id()).orElseThrow());
    }

    @Test
    void aNewStandardPatronCanBuyStraightAway() {
        Fixture f = new Fixture();
        Patron sara = f.desk.addPatron("Sara Ali", PatronCategory.STANDARD);

        f.service.sell(HAMLET, List.of(seat("C5")), sara.id());

        assertEquals(sara.id(), f.service.bookingOn(HAMLET, seat("C5")).orElseThrow().patron());
    }

    @Test
    void theTypeDecidesTheSeatLimit() {
        Fixture f = new Fixture();
        Patron standard = f.desk.addPatron("Sara Ali", PatronCategory.STANDARD);
        Patron member = f.desk.addPatron("Omar Aziz", PatronCategory.MEMBER);

        assertThrows(PolicyViolationException.class, () -> f.service.sell(HAMLET, rowOf("A", 7), standard.id()));
        assertDoesNotThrow(() -> f.service.sell(HAMLET, rowOf("B", 10), member.id()));
        assertNotEquals(standard.id(), member.id());
    }

    @Test
    void aNewGroupStillNeedsTheFlagAndAnApproval() {
        Fixture f = new Fixture();
        Patron club = f.desk.addPatron("Hawler Book Club", PatronCategory.GROUP);

        assertThrows(FeatureDisabledException.class, () -> f.service.sell(HAMLET, rowOf("A", 10), club.id()));

        f.flags.set(FeatureFlags.GROUP_BOOKING, true);
        f.approvals.add(new GroupApproval(club.id(), HAMLET, LocalDate.of(2026, 12, 31), false));
        assertDoesNotThrow(() -> f.service.sell(HAMLET, rowOf("A", 10), club.id()));
    }

    @Test
    void aCounterPatronCanStillBuyWhileTheRegistryIsDown() {
        Fixture f = new Fixture();
        Patron sara = f.desk.addPatron("Sara Ali", PatronCategory.STANDARD);
        f.registry.switchOff();

        assertDoesNotThrow(() -> f.service.sell(HAMLET, List.of(seat("C5")), sara.id()));
    }

    @Test
    void aBadNameOrMissingTypeIsRefusedAndNothingIsAdded() {
        Fixture f = new Fixture();

        assertThrows(InvalidNameException.class, () -> f.desk.addPatron("   ", PatronCategory.STANDARD));
        assertThrows(InvalidNameException.class, () -> f.desk.addPatron("Sara!!", PatronCategory.STANDARD));
        assertThrows(IllegalArgumentException.class, () -> f.desk.addPatron("Sara Ali", null));

        assertEquals("C1", f.desk.addPatron("Sara Ali", PatronCategory.STANDARD).id().value());
    }

    @Test
    void privilegesAreReadableForEveryType() {
        Fixture f = new Fixture();

        assertEquals("at most 6 seats per performance; reservations last 15 min",
                f.service.privilegesOf(PatronCategory.STANDARD));
        assertEquals("at most 10 seats per performance; reservations last 30 min",
                f.service.privilegesOf(PatronCategory.MEMBER));
        assertEquals("one group block of at most 40 seats per performance; reservations last 1 day",
                f.service.privilegesOf(PatronCategory.GROUP));
    }
}
