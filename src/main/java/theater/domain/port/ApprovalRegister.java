package theater.domain.port;

import java.util.Optional;
import theater.domain.PatronId;
import theater.domain.PerformanceId;

/** CR-01: where group approvals are recorded. The first implementation reads a CSV file. */
public interface ApprovalRegister {

    /** Empty if there is no record. ApprovalRegisterException if the register cannot be read. */
    Optional<GroupApproval> find(PatronId patron, PerformanceId performance);
}
