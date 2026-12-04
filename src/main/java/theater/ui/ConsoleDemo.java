package theater.ui;

import java.nio.file.Path;
import java.time.Clock;
import java.util.List;
import theater.application.BoxOfficeService;
import theater.domain.BoxOfficeException;
import theater.domain.Booking;
import theater.domain.PatronId;
import theater.domain.PerformanceId;
import theater.domain.SeatHold;
import theater.domain.SeatId;

/** A scripted journey with fixed synthetic data, for a run without a screen (and for CI logs). */
final class ConsoleDemo {

    private ConsoleDemo() {
    }

    static void run(Path approvalFile) {
        CompositionRoot root = new CompositionRoot(Clock.systemDefaultZone(), approvalFile, System.out::println);
        BoxOfficeService box = root.service();
        PerformanceId hamlet = PerformanceId.of("HAMLET-1218");

        System.out.println("Free seats before: " + box.freeSeats(hamlet).size());
        SeatHold hold = box.hold(hamlet, List.of(SeatId.of("C", 5), SeatId.of("C", 6)), PatronId.of("P100"));
        System.out.println("Held " + hold.seats() + " as " + hold.id() + " until " + hold.expiresAt());
        try {
            box.hold(hamlet, List.of(SeatId.of("C", 5)), PatronId.of("P200"));
        } catch (BoxOfficeException refused) {
            System.out.println("Refused: " + refused.getMessage());
        }
        System.out.println(box.confirm(hold.id()).message());
        Booking booking = box.bookings().get(0);
        box.checkIn(booking.id());
        try {
            box.cancel(booking.id());
        } catch (IllegalStateException refused) {
            System.out.println("Refused: " + refused.getMessage());
        }
        try {
            box.hold(hamlet, List.of(SeatId.of("F", 1)), PatronId.of("P300"));
        } catch (BoxOfficeException refused) {
            System.out.println("Refused: " + refused.getMessage());
        }
        System.out.println("Free seats after: " + box.freeSeats(hamlet).size());
    }
}
