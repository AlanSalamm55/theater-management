package theater.support;

import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import theater.domain.PatronId;
import theater.domain.PerformanceId;
import theater.domain.port.ApprovalRegister;
import theater.domain.port.ApprovalRegisterException;
import theater.domain.port.GroupApproval;

/** Fake register in memory that also counts lookups, so a test can prove it was never opened. */
public final class CountingApprovalRegister implements ApprovalRegister {

    private final Map<String, GroupApproval> approvals = new HashMap<>();
    private int lookups;
    private boolean corrupted;

    public CountingApprovalRegister add(GroupApproval approval) {
        approvals.put(approval.patron() + "|" + approval.performance(), approval);
        return this;
    }

    public void corrupt() {
        corrupted = true;
    }

    public int lookups() {
        return lookups;
    }

    @Override
    public Optional<GroupApproval> find(PatronId patron, PerformanceId performance) {
        lookups++;
        if (corrupted) {
            throw new ApprovalRegisterException("malformed line: P300,,banana");
        }
        return Optional.ofNullable(approvals.get(patron + "|" + performance));
    }
}
