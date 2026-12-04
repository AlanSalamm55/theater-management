package theater.application;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static theater.support.Fixture.HAMLET;
import static theater.support.Fixture.seat;

import java.util.List;
import org.junit.jupiter.api.Test;
import theater.domain.Patron;
import theater.domain.PatronCategory;
import theater.domain.PolicyViolationException;
import theater.domain.SeatId;
import theater.support.Fixture;

/** US-09: a customer who is not in the registry can still buy, with their own limit. */
class WalkInCustomerTest {

    private static List<SeatId> rowOf(String row, int count) {
        return java.util.stream.IntStream.rangeClosed(1, count).mapToObj(n -> seat(row + n)).toList();
    }

    @Test
    void aNewCustomerGetsTheirOwnCardAndIsStandard() {
        Fixture f = new Fixture();

        Patron sara = f.desk.registerWalkIn("  Sara Ali ");

        assertEquals("Sara Ali", sara.name());
        assertEquals(PatronCategory.STANDARD, sara.category());
        assertEquals(sara, f.service.patron(sara.id()).orElseThrow());
    }

    @Test
    void aNewCustomerCanBuyStraightAway() {
        Fixture f = new Fixture();
        Patron sara = f.desk.registerWalkIn("Sara Ali");

        f.service.sell(HAMLET, List.of(seat("C5")), sara.id());

        assertEquals(sara.id(), f.service.bookingOn(HAMLET, seat("C5")).orElseThrow().patron());
    }

    @Test
    void eachWalkInHasTheirOwnSixSeatLimit() {
        Fixture f = new Fixture();
        Patron sara = f.desk.registerWalkIn("Sara Ali");
        Patron omar = f.desk.registerWalkIn("Omar Aziz");
        f.service.sell(HAMLET, rowOf("A", 6), sara.id());

        assertThrows(PolicyViolationException.class, () -> f.service.sell(HAMLET, List.of(seat("B1")), sara.id()));
        assertDoesNotThrow(() -> f.service.sell(HAMLET, rowOf("B", 6), omar.id()));
        assertNotEquals(sara.id(), omar.id());
    }

    @Test
    void aWalkInCanStillBuyWhileTheRegistryIsDown() {
        Fixture f = new Fixture();
        Patron sara = f.desk.registerWalkIn("Sara Ali");
        f.registry.switchOff();

        assertDoesNotThrow(() -> f.service.sell(HAMLET, List.of(seat("C5")), sara.id()));
    }

    @Test
    void aBlankNameIsRefused() {
        Fixture f = new Fixture();

        assertThrows(IllegalArgumentException.class, () -> f.desk.registerWalkIn("   "));
        assertThrows(IllegalArgumentException.class, () -> f.desk.registerWalkIn(null));
    }
}
