package theater.domain;

import java.time.Instant;
import java.util.List;
import java.util.Objects;

/**
 * Seats kept for a patron while they decide. A hold is its own object rather than a
 * flag on the seat (ADR-001 in docs): it has a patron and a lifetime, a seat has neither.
 */
public final class SeatHold {

    private final HoldId id;
    private final PerformanceId performance;
    private final List<SeatId> seats;
    private final PatronId patron;
    private final TimeWindow life;

    public SeatHold(HoldId id, PerformanceId performance, List<SeatId> seats, PatronId patron, TimeWindow life) {
        this.id = Objects.requireNonNull(id, "id");
        this.performance = Objects.requireNonNull(performance, "performance");
        this.seats = List.copyOf(Objects.requireNonNull(seats, "seats"));
        this.patron = Objects.requireNonNull(patron, "patron");
        this.life = Objects.requireNonNull(life, "life");
        if (this.seats.isEmpty()) {
            throw new IllegalArgumentException("a hold must cover at least one seat");
        }
    }

    public HoldId id() {
        return id;
    }

    public PerformanceId performance() {
        return performance;
    }

    /** An unmodifiable snapshot of the held seats. */
    public List<SeatId> seats() {
        return seats;
    }

    public PatronId patron() {
        return patron;
    }

    public Instant expiresAt() {
        return life.end();
    }

    /** Is this hold still blocking its seats at this instant? Half-open, so not at expiry. */
    public boolean isLiveAt(Instant moment) {
        return life.contains(moment);
    }

    public boolean covers(SeatId seatId) {
        return seats.contains(seatId);
    }
}
