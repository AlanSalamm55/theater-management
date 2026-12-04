package theater.domain;

import java.time.Instant;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.Map;

/**
 * Answers one question: what state is each seat of a performance in, at a given instant?
 *
 * A calculation, not a command. It reads what it is given and changes nothing, not even
 * a hold that has just lapsed. That is the rule US-02 is really about.
 */
public final class SeatAvailability {

    public Map<SeatId, SeatState> seatMap(Performance performance,
                                          Collection<SeatHold> holds,
                                          Collection<Booking> bookings,
                                          Instant now) {
        Map<SeatId, SeatState> map = new LinkedHashMap<>();
        for (Seat seat : performance.seats()) {
            map.put(seat.id(), stateOf(seat, performance.id(), holds, bookings, now));
        }
        return Map.copyOf(map);
    }

    private SeatState stateOf(Seat seat, PerformanceId performance,
                              Collection<SeatHold> holds, Collection<Booking> bookings, Instant now) {
        if (!seat.isInService()) {
            return SeatState.OUT_OF_SERVICE;
        }
        boolean sold = bookings.stream()
                .anyMatch(b -> b.performance().equals(performance) && b.covers(seat.id()));
        if (sold) {
            return SeatState.SOLD;
        }
        boolean held = holds.stream()
                .anyMatch(h -> h.performance().equals(performance) && h.isLiveAt(now) && h.covers(seat.id()));
        return held ? SeatState.HELD : SeatState.FREE;
    }
}
