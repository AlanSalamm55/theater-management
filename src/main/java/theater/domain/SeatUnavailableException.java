package theater.domain;

/** The seat is held, sold or out of service. */
public final class SeatUnavailableException extends BoxOfficeException {

    public SeatUnavailableException(SeatId id) {
        super("Seat " + id + " is not free");
    }
}
