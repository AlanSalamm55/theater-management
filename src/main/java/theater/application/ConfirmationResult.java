package theater.application;

import java.util.Objects;
import theater.domain.Booking;

/** What a confirm returns: the booking, which always exists, and whether the patron was told. */
public record ConfirmationResult(Booking booking, boolean noticeDelivered) {

    public ConfirmationResult {
        Objects.requireNonNull(booking, "booking");
    }

    /** The line the clerk reads. A failed notice does not undo the sale. */
    public String message() {
        String sold = "Confirmed " + booking.id() + " for " + booking.patron() + ": " + booking.seats();
        return noticeDelivered ? sold : sold + " (booking kept; the confirmation notice could not be sent)";
    }
}
