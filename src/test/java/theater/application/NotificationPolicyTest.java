package theater.application;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static theater.support.Fixture.HAMLET;
import static theater.support.Fixture.seat;

import java.time.Duration;
import java.util.List;
import org.junit.jupiter.api.Test;
import theater.domain.HoldNotLiveException;
import theater.domain.PatronId;
import theater.domain.SeatHold;
import theater.domain.SeatState;
import theater.domain.port.Notice;
import theater.domain.port.NotificationException;
import theater.support.Fixture;

/** The confirmation notice: spy for payload and count, fault double for the failure policy. */
class NotificationPolicyTest {

    private static final PatronId RAWA = PatronId.of("P100");

    @Test
    void confirmingSendsExactlyOneNoticeWithTheBookingInIt() {
        Fixture f = new Fixture();
        SeatHold hold = f.service.hold(HAMLET, List.of(seat("C5"), seat("C6")), RAWA);

        ConfirmationResult result = f.service.confirm(hold.id());

        assertEquals(List.of(new Notice(RAWA, "Your booking " + result.booking().id()
                + " for HAMLET-1218 is confirmed: seats [C5, C6]")), f.spy.sent());
        assertTrue(result.noticeDelivered());
    }

    @Test
    void aRefusedConfirmationSendsNothing() {
        Fixture f = new Fixture();
        SeatHold hold = f.service.hold(HAMLET, List.of(seat("C5")), RAWA);
        f.clock.advanceBy(Duration.ofMinutes(16));

        assertThrows(HoldNotLiveException.class, () -> f.service.confirm(hold.id()));

        assertEquals(0, f.spy.sent().size());
    }

    @Test
    void whenTheNoticeFailsTheBookingIsKeptAndTheResultSaysSo() {
        int[] attempts = {0};
        Fixture f = new Fixture(notice -> {
            attempts[0]++;
            throw new NotificationException("mail server down");
        });
        SeatHold hold = f.service.hold(HAMLET, List.of(seat("C5")), RAWA);

        ConfirmationResult result = f.service.confirm(hold.id());

        assertFalse(result.noticeDelivered());
        assertEquals(1, attempts[0], "one attempt, no hidden retry");
        assertEquals(1, f.service.bookings().size());
        assertEquals(SeatState.SOLD, f.service.seatMap(HAMLET).get(seat("C5")));
        assertTrue(result.message().contains("booking kept"));
    }

    @Test
    void anUndeclaredExceptionIsADefectAndIsNotSwallowed() {
        Fixture f = new Fixture(notice -> {
            throw new IllegalStateException("bug in the sender");
        });
        SeatHold hold = f.service.hold(HAMLET, List.of(seat("C5")), RAWA);

        assertThrows(IllegalStateException.class, () -> f.service.confirm(hold.id()));
    }
}
