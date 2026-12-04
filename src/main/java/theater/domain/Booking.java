package theater.domain;

import java.time.Instant;
import java.util.List;
import java.util.Objects;

/**
 * Seats sold to a patron for a performance, and the State pattern for its lifecycle.
 *
 * The transition table (docs/milestone-3/02-strategy-and-state-models.md):
 *
 * <pre>
 *   status       checkIn      complete     cancel
 *   CONFIRMED    CHECKED_IN   reject       CANCELLED
 *   CHECKED_IN   reject       COMPLETED    reject
 *   COMPLETED    reject       reject       reject
 *   CANCELLED    reject       reject       reject
 * </pre>
 *
 * Each private Phase constant is a state object and lists only the actions it allows.
 * There is no setStatus: the only way to move is through a reviewed operation, and a
 * rejected operation throws before the assignment, so the status stays as it was.
 */
public final class Booking {

    private final BookingId id;
    private final PerformanceId performance;
    private final List<SeatId> seats;
    private final PatronId patron;
    private final Instant confirmedAt;
    private Phase phase = Phase.CONFIRMED;

    public Booking(BookingId id, PerformanceId performance, List<SeatId> seats, PatronId patron, Instant confirmedAt) {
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

    public PatronId patron() {
        return patron;
    }

    public Instant confirmedAt() {
        return confirmedAt;
    }

    public BookingStatus status() {
        return phase.status;
    }

    /** True while this booking keeps its seats off sale. */
    public boolean covers(SeatId seatId) {
        return phase.status.holdsSeats() && seats.contains(seatId);
    }

    /** The patron arrived and the ticket was scanned. */
    public void checkIn() {
        phase = phase.checkIn();
    }

    /** The performance is over for this patron. */
    public void complete() {
        phase = phase.complete();
    }

    /** US-05: give the seats back. Only before the patron is inside. */
    public void cancel() {
        phase = phase.cancel();
    }

    private enum Phase {
        CONFIRMED(BookingStatus.CONFIRMED) {
            @Override Phase checkIn() { return CHECKED_IN; }
            @Override Phase cancel() { return CANCELLED; }
        },
        CHECKED_IN(BookingStatus.CHECKED_IN) {
            @Override Phase complete() { return COMPLETED; }
        },
        COMPLETED(BookingStatus.COMPLETED),
        CANCELLED(BookingStatus.CANCELLED);

        private final BookingStatus status;

        Phase(BookingStatus status) {
            this.status = status;
        }

        // Defaults: anything a state does not override is rejected.
        Phase checkIn() { throw rejected("check in"); }
        Phase complete() { throw rejected("complete"); }
        Phase cancel() { throw rejected("cancel"); }

        private IllegalStateException rejected(String action) {
            return new IllegalStateException("Cannot " + action + " a " + status + " booking");
        }
    }
}
