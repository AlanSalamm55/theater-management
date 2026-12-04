package theater;

import java.time.Instant;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;

/**
 * Answers one question: which seats of a performance are free at a given instant?
 *
 * It is separate from the box office because it is a calculation, not a command. It
 * reads what it is given and changes nothing, which is the rule US-02 is really about.
 */
final class SeatAvailability {

    List<SeatId> freeSeats(Performance performance,
                           Collection<SeatHold> holds,
                           Collection<Booking> bookings,
                           Instant now) {
        List<SeatId> free = new ArrayList<>();
        for (Seat seat : performance.seats()) {
            if (!seat.isInService()) {
                continue;
            }
            if (isBooked(seat.id(), performance.id(), bookings)) {
                continue;
            }
            if (isHeld(seat.id(), performance.id(), holds, now)) {
                continue;
            }
            free.add(seat.id());
        }
        return List.copyOf(free);
    }

    private boolean isBooked(SeatId seat, PerformanceId performance, Collection<Booking> bookings) {
        return bookings.stream()
                .filter(booking -> booking.performance().equals(performance))
                .anyMatch(booking -> booking.covers(seat));
    }

    private boolean isHeld(SeatId seat, PerformanceId performance,
                           Collection<SeatHold> holds, Instant now) {
        return holds.stream()
                .filter(hold -> hold.performance().equals(performance))
                .filter(hold -> hold.isLiveAt(now))
                .anyMatch(hold -> hold.covers(seat));
    }
}
