package theater.domain;

/**
 * What the house knows about a seat itself.
 *
 * Holds and bookings are deliberately not statuses here: a seat does not know who
 * wants it, only whether it can be sold at all.
 */
public enum SeatStatus {
    AVAILABLE,
    OUT_OF_SERVICE
}
