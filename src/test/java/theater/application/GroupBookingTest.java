package theater.application;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static theater.support.Fixture.HAMLET;
import static theater.support.Fixture.seat;

import java.time.Duration;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import theater.domain.ApprovalRequiredException;
import theater.domain.FeatureDisabledException;
import theater.domain.PatronId;
import theater.domain.PolicyViolationException;
import theater.domain.SeatHold;
import theater.domain.SeatId;
import theater.domain.port.FeatureFlags;
import theater.domain.port.GroupApproval;
import theater.support.Fixture;

/** CR-01 end to end through the service: the four journeys in docs/milestone-4/03. */
class GroupBookingTest {

    private static final PatronId SCHOOL = PatronId.of("P300");

    private static List<SeatId> rowOf(String row, int count) {
        List<SeatId> seats = new ArrayList<>();
        for (int n = 1; n <= count; n++) {
            seats.add(seat(row + n));
        }
        return seats;
    }

    private static Fixture withApproval(LocalDate validUntil, boolean revoked) {
        Fixture f = new Fixture();
        f.approvals.add(new GroupApproval(SCHOOL, HAMLET, validUntil, revoked));
        return f;
    }

    @Test
    void journey1_flagOff_groupIsRefusedAndTheRegisterIsNeverOpened() {
        Fixture f = withApproval(LocalDate.of(2026, 12, 31), false);

        assertThrows(FeatureDisabledException.class, () -> f.service.hold(HAMLET, rowOf("A", 10), SCHOOL));

        assertEquals(0, f.approvals.lookups());
        assertEquals(50, f.service.freeSeats(HAMLET).size());
    }

    @Test
    void journey1_flagOff_standardAndMemberBookingAreUnchanged() {
        Fixture f = new Fixture();

        assertDoesNotThrow(() -> f.service.hold(HAMLET, rowOf("A", 6), PatronId.of("P100")));
        assertDoesNotThrow(() -> f.service.hold(HAMLET, rowOf("B", 10), PatronId.of("P200")));
    }

    @Test
    void journey2_flagOnWithALiveApproval_aBlockOfTwentyIsHeldForADay() {
        Fixture f = withApproval(LocalDate.of(2026, 12, 31), false);
        f.flags.set(FeatureFlags.GROUP_BOOKING, true);
        List<SeatId> block = new ArrayList<>(rowOf("A", 10));
        block.addAll(rowOf("B", 10));

        SeatHold hold = f.service.hold(HAMLET, block, SCHOOL);

        assertEquals(20, hold.seats().size());
        assertEquals(Fixture.NOON.plus(Duration.ofDays(1)), hold.expiresAt());
        assertEquals(20, f.service.confirm(hold.id()).booking().seats().size());
    }

    @Test
    void journey3_flagOnButNoApproval_isRefused() {
        Fixture f = new Fixture();
        f.flags.set(FeatureFlags.GROUP_BOOKING, true);

        assertThrows(ApprovalRequiredException.class, () -> f.service.hold(HAMLET, rowOf("A", 5), SCHOOL));
    }

    @Test
    void journey3_flagOnButApprovalExpired_isRefused() {
        Fixture f = withApproval(LocalDate.of(2026, 12, 4), false);           // yesterday
        f.flags.set(FeatureFlags.GROUP_BOOKING, true);

        assertThrows(ApprovalRequiredException.class, () -> f.service.hold(HAMLET, rowOf("A", 5), SCHOOL));
    }

    @Test
    void journey3_approvalIsStillValidOnItsLastDay() {
        Fixture f = withApproval(LocalDate.of(2026, 12, 5), false);           // today
        f.flags.set(FeatureFlags.GROUP_BOOKING, true);

        assertDoesNotThrow(() -> f.service.hold(HAMLET, rowOf("A", 5), SCHOOL));
    }

    @Test
    void journey3_flagOnButApprovalRevoked_isRefused() {
        Fixture f = withApproval(LocalDate.of(2026, 12, 31), true);
        f.flags.set(FeatureFlags.GROUP_BOOKING, true);

        assertThrows(ApprovalRequiredException.class, () -> f.service.hold(HAMLET, rowOf("A", 5), SCHOOL));
    }

    @Test
    void journey3_flagOnButOverTheLimit_isRefusedBeforeTheRegisterIsRead() {
        Fixture f = withApproval(LocalDate.of(2026, 12, 31), false);
        f.flags.set(FeatureFlags.GROUP_BOOKING, true);
        List<SeatId> tooMany = new ArrayList<>();
        for (String row : new String[] {"A", "B", "C", "D", "E"}) {
            tooMany.addAll(rowOf(row, 9));                                    // 45 seats
        }

        assertThrows(PolicyViolationException.class, () -> f.service.hold(HAMLET, tooMany, SCHOOL));
        assertEquals(0, f.approvals.lookups());
    }

    @Test
    void journey4_flagOnButRegisterCorrupted_failsClosed() {
        Fixture f = withApproval(LocalDate.of(2026, 12, 31), false);
        f.flags.set(FeatureFlags.GROUP_BOOKING, true);
        f.approvals.corrupt();

        assertThrows(ApprovalRequiredException.class, () -> f.service.hold(HAMLET, rowOf("A", 5), SCHOOL));
        assertEquals(50, f.service.freeSeats(HAMLET).size());
    }

    @Test
    void rollback_turningTheFlagOffAgainStopsNewGroupHolds() {
        Fixture f = withApproval(LocalDate.of(2026, 12, 31), false);
        f.flags.set(FeatureFlags.GROUP_BOOKING, true);
        f.service.hold(HAMLET, rowOf("A", 5), SCHOOL);

        f.flags.set(FeatureFlags.GROUP_BOOKING, false);

        assertThrows(FeatureDisabledException.class, () -> f.service.hold(theater.support.Fixture.MACBETH,
                rowOf("A", 5), SCHOOL));
        assertEquals(1, f.service.liveHolds().size(), "an existing group hold is kept");
    }
}
