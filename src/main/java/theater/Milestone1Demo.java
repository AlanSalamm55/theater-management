package theater;

import java.time.Clock;
import java.time.Instant;
import java.time.ZoneOffset;
import java.util.List;

/**
 * The scripted journey for the demonstration. Fixed synthetic data, no interaction,
 * same result on every run.
 *
 * It shows the whole MVP: load a performance, list the free seats, hold two seats,
 * confirm them, and show that asking a question never changes the answer.
 */
public final class Milestone1Demo {

    private static final Instant DOORS = Instant.parse("2026-12-05T18:00:00Z");

    public static void main(String[] args) {
        Clock clock = Clock.fixed(DOORS, ZoneOffset.UTC);
        BoxOffice boxOffice = new BoxOffice(clock, HoldPolicy.houseDefault());

        PerformanceId tonight = PerformanceId.of("HAMLET-05DEC");
        boxOffice.openPerformance(new Performance(
                tonight,
                "Hamlet",
                Instant.parse("2026-12-05T19:00:00Z"),
                Instant.parse("2026-12-05T21:30:00Z"),
                BoxOffice.plan(new String[] {"A", "B"}, 5)));

        System.out.println("Performance: Hamlet, 5 December, 10 seats");
        System.out.println("Free now:          " + boxOffice.freeSeats(tonight));

        boxOffice.takeOutOfService(tonight, SeatId.of("B", 3));
        System.out.println("After B3 damaged:  " + boxOffice.freeSeats(tonight));

        SeatHold hold = boxOffice.hold(tonight, List.of(SeatId.of("A", 1), SeatId.of("A", 2)), "Amanj");
        System.out.println("Held for Amanj:    " + hold.seats() + " until " + hold.expiresAt());
        System.out.println("Free while held:   " + boxOffice.freeSeats(tonight));

        Booking booking = boxOffice.confirm(hold.id());
        System.out.println("Confirmed:         " + booking.seats() + " for " + booking.patron());

        System.out.println("Asked again:       " + boxOffice.freeSeats(tonight));
        System.out.println("Bookings: " + boxOffice.bookings().size() + ", live holds: " + boxOffice.holds().size());
    }
}
