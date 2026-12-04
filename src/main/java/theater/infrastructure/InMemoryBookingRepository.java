package theater.infrastructure;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import theater.domain.Booking;
import theater.domain.BookingId;
import theater.domain.port.BookingRepository;

/** In memory (ADR-002). */
public final class InMemoryBookingRepository implements BookingRepository {

    private final Map<BookingId, Booking> store = new LinkedHashMap<>();

    @Override
    public void save(Booking booking) {
        store.put(booking.id(), booking);
    }

    @Override
    public Optional<Booking> find(BookingId id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public List<Booking> all() {
        return List.copyOf(store.values());
    }
}
