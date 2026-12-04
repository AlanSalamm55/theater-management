package theater.domain;

import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * One show at one time, with the seating plan it is sold against. An entity: two
 * performances of the same title at the same time are still two performances.
 */
public final class Performance {

    private final PerformanceId id;
    private final String title;
    private final TimeWindow window;
    private final Map<SeatId, Seat> seats = new LinkedHashMap<>();

    public Performance(PerformanceId id, String title, Instant start, Instant end, List<SeatId> plan) {
        this.id = Objects.requireNonNull(id, "id");
        this.title = Objects.requireNonNull(title, "title");
        this.window = TimeWindow.of(start, end);
        Objects.requireNonNull(plan, "plan");
        if (plan.isEmpty()) {
            throw new IllegalArgumentException("a performance needs at least one seat");
        }
        for (SeatId seatId : plan) {
            seats.put(seatId, new Seat(seatId));
        }
    }

    public PerformanceId id() {
        return id;
    }

    public String title() {
        return title;
    }

    public TimeWindow window() {
        return window;
    }

    /** An unmodifiable snapshot: a caller cannot add or remove seats through this list. */
    public List<Seat> seats() {
        return List.copyOf(seats.values());
    }

    public Seat seat(SeatId seatId) {
        Seat seat = seats.get(seatId);
        if (seat == null) {
            throw new UnknownSeatException(seatId);
        }
        return seat;
    }

    public boolean hasSeat(SeatId seatId) {
        return seats.containsKey(seatId);
    }

    @Override
    public String toString() {
        return id + " " + title;
    }
}
