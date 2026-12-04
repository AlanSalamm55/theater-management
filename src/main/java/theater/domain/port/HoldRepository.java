package theater.domain.port;

import java.util.List;
import java.util.Optional;
import theater.domain.HoldId;
import theater.domain.SeatHold;

/** Storage for seat holds. */
public interface HoldRepository {

    void save(SeatHold hold);

    Optional<SeatHold> find(HoldId id);

    void remove(HoldId id);

    /** An unmodifiable snapshot. */
    List<SeatHold> all();
}
