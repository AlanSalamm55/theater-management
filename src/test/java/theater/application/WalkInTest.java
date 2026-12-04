package theater.application;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static theater.support.Fixture.HAMLET;
import static theater.support.Fixture.seat;

import java.util.List;
import java.util.stream.IntStream;
import org.junit.jupiter.api.Test;
import theater.domain.InvalidNameException;
import theater.domain.Patron;
import theater.domain.PatronCategory;
import theater.domain.PolicyViolationException;
import theater.domain.SeatId;
import theater.support.Fixture;

/** US-10: a walk-in buys without registering, and still has a limit of their own. */
class WalkInTest {

    private static List<SeatId> rowOf(String row, int count) {
        return IntStream.rangeClosed(1, count).mapToObj(n -> seat(row + n)).toList();
    }

    @Test
    void aWalkInIsStandardWithAWCard() {
        Fixture f = new Fixture();

        Patron walkIn = f.desk.addWalkIn("Omar Aziz");

        assertEquals("W1", walkIn.id().value());
        assertEquals(PatronCategory.STANDARD, walkIn.category());
        assertEquals("Omar Aziz", f.service.patron(walkIn.id()).orElseThrow().name());
    }

    @Test
    void aWalkInNeedNotGiveAName() {
        Fixture f = new Fixture();

        assertEquals(CustomerDesk.UNNAMED_WALK_IN, f.desk.addWalkIn("  ").name());
        assertEquals(CustomerDesk.UNNAMED_WALK_IN, f.desk.addWalkIn(null).name());
    }

    @Test
    void aNameAWalkInDoesGiveMustStillBeValid() {
        Fixture f = new Fixture();

        assertThrows(InvalidNameException.class, () -> f.desk.addWalkIn("@@@"));
    }

    @Test
    void twoWalkInsDoNotShareOneLimit() {
        Fixture f = new Fixture();
        Patron first = f.desk.addWalkIn(null);
        Patron second = f.desk.addWalkIn(null);
        f.service.sell(HAMLET, rowOf("A", 6), first.id());

        assertThrows(PolicyViolationException.class, () -> f.service.sell(HAMLET, List.of(seat("B1")), first.id()));
        assertDoesNotThrow(() -> f.service.sell(HAMLET, rowOf("B", 6), second.id()));
    }

    @Test
    void walkInAndRegisteredCardsNeverClash() {
        Fixture f = new Fixture();

        Patron walkIn = f.desk.addWalkIn(null);
        Patron patron = f.desk.addPatron("Sara Ali", PatronCategory.MEMBER);

        assertEquals("W1", walkIn.id().value());
        assertEquals("C1", patron.id().value());
    }
}
