package theater.domain;

/** Asked for a seat that is not in the seating plan. */
public final class UnknownSeatException extends BoxOfficeException {

    public UnknownSeatException(SeatId id) {
        super("No such seat: " + id);
    }
}
