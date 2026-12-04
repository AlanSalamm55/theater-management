package theater.domain.port;

import java.util.List;
import java.util.Optional;
import theater.domain.Booking;
import theater.domain.BookingId;

/** Storage for bookings. A booking is never deleted; a cancelled one stays as a record. */
public interface BookingRepository {

    void save(Booking booking);

    Optional<Booking> find(BookingId id);

    /** An unmodifiable snapshot. */
    List<Booking> all();
}
