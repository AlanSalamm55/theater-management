package theater.domain.port;

import java.time.LocalDate;
import java.util.Objects;
import theater.domain.PatronId;
import theater.domain.PerformanceId;

/** CR-01: one line of the group approval register. Live only if approved and not yet expired. */
public record GroupApproval(PatronId patron, PerformanceId performance, LocalDate validUntil, boolean revoked) {

    public GroupApproval {
        Objects.requireNonNull(patron, "patron");
        Objects.requireNonNull(performance, "performance");
        Objects.requireNonNull(validUntil, "validUntil");
    }

    /** validUntil is the last day the approval covers, inclusive. */
    public boolean isLiveOn(LocalDate day) {
        return !revoked && !day.isAfter(validUntil);
    }
}
