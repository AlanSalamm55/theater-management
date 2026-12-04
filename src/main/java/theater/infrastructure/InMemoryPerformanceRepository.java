package theater.infrastructure;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;
import theater.domain.Performance;
import theater.domain.PerformanceId;
import theater.domain.port.PerformanceRepository;

/** In memory (ADR-002): a restart loses everything. Naming the port does not make it durable. */
public final class InMemoryPerformanceRepository implements PerformanceRepository {

    private final Map<PerformanceId, Performance> store = new LinkedHashMap<>();

    @Override
    public void save(Performance performance) {
        store.put(performance.id(), performance);
    }

    @Override
    public Optional<Performance> find(PerformanceId id) {
        return Optional.ofNullable(store.get(id));
    }

    @Override
    public List<Performance> all() {
        return List.copyOf(store.values());
    }
}
