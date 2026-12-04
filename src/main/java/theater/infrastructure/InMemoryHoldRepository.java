package theater.infrastructure;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import theater.domain.HoldId;
import theater.domain.SeatHold;
import theater.domain.port.HoldRepository;

/** In memory (ADR-002). Also the Fake the tests use: real behaviour, no file or database. */
public final class InMemoryHoldRepository implements HoldRepository {

    private final Map<HoldId, SeatHold> store = new LinkedHashMap<>();

    @Override
    public void save(SeatHold hold) {
        store.put(hold.id(), hold);
    }

    @Override
    public Optional<SeatHold> find(HoldId id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public void remove(HoldId id) {
        store.remove(id);
    }

    @Override
    public List<SeatHold> all() {
        return List.copyOf(store.values());
    }
}
