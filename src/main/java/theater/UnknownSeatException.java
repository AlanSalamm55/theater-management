package theater;

/** The seat is not in this performance's seating plan. */
public final class UnknownSeatException extends BoxOfficeException {

    public UnknownSeatException(SeatId id) {
        super("Unknown seat: " + id);
    }
}
