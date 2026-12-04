package theater;

/** The seat cannot be held: it is out of service, already booked, or held by someone else. */
public final class SeatUnavailableException extends BoxOfficeException {

    public SeatUnavailableException(SeatId id) {
        super("Seat is not available: " + id);
    }
}
