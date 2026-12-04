package theater.domain;

/** Where a booking is in its life. Read-only for callers: it changes only through Booking's operations. */
public enum BookingStatus {
    CONFIRMED,
    CHECKED_IN,
    COMPLETED,
    CANCELLED;

    /** Does a booking in this status still hold its seats? Only a cancellation gives them back. */
    public boolean holdsSeats() {
        return this != CANCELLED;
    }
}
