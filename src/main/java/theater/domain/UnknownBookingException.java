package theater.domain;

/** Asked about a booking that does not exist. */
public final class UnknownBookingException extends BoxOfficeException {

    public UnknownBookingException(BookingId id) {
        super("Unknown booking: " + id);
    }
}
