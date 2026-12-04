package theater;

import java.util.Objects;

/** A seat in the auditorium, and whether it can be sold at all. */
public final class Seat {

    private final SeatId id;
    private SeatStatus status;

    public Seat(SeatId id) {
        this.id = Objects.requireNonNull(id, "id");
        this.status = SeatStatus.AVAILABLE;
    }

    public SeatId id() {
        return id;
    }

    public SeatStatus status() {
        return status;
    }

    public boolean isInService() {
        return status == SeatStatus.AVAILABLE;
    }

    /** US-06: a damaged seat is never sold. */
    public void takeOutOfService() {
        this.status = SeatStatus.OUT_OF_SERVICE;
    }

    public void returnToService() {
        this.status = SeatStatus.AVAILABLE;
    }
}
