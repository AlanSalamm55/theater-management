package theater;

import java.time.Instant;
import java.util.List;
import java.util.Objects;

/** Seats sold to a patron for a performance. Unlike a hold, it does not lapse. */
public final class Booking {

    private final BookingId id;
    private final PerformanceId performance;
    private final List<SeatId> seats;
    private final String patron;
    private final Instant confirmedAt;

    public Booking(BookingId id, PerformanceId performance, List<SeatId> seats,
                   String patron, Instant confirmedAt) {
        this.id = Objects.requireNonNull(id, "id");
        this.performance = Objects.requireNonNull(performance, "performance");
        this.seats = List.copyOf(Objects.requireNonNull(seats, "seats"));
        this.patron = Objects.requireNonNull(patron, "patron");
        this.confirmedAt = Objects.requireNonNull(confirmedAt, "confirmedAt");
    }

    public BookingId id() {
        return id;
    }

    public PerformanceId performance() {
        return performance;
    }

    /** An unmodifiable snapshot of the booked seats. */
    public List<SeatId> seats() {
        return seats;
    }

    public String patron() {
        return patron;
    }

    public Instant confirmedAt() {
        return confirmedAt;
    }

    public boolean covers(SeatId seatId) {
        return seats.contains(seatId);
    }
}
