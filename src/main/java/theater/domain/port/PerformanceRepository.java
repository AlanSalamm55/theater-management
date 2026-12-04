package theater.domain.port;

import java.util.List;
import java.util.Optional;
import theater.domain.Performance;
import theater.domain.PerformanceId;

/** Storage for performances, owned by the domain and implemented in infrastructure (DIP). */
public interface PerformanceRepository {

    void save(Performance performance);

    Optional<Performance> find(PerformanceId id);

    /** An unmodifiable snapshot in the order the performances were opened. */
    List<Performance> all();
}
