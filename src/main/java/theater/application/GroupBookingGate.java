package theater.application;

import java.time.Clock;
import java.time.LocalDate;
import java.util.Objects;
import theater.domain.ApprovalRequiredException;
import theater.domain.FeatureDisabledException;
import theater.domain.PatronId;
import theater.domain.PerformanceId;
import theater.domain.port.ApprovalRegister;
import theater.domain.port.ApprovalRegisterException;
import theater.domain.port.FeatureFlags;
import theater.domain.port.GroupApproval;

/**
 * CR-01: may this group buy for this performance right now?
 *
 * Kept out of PatronPolicy on purpose. A policy is a pure rule over two numbers; this
 * check reads a file, depends on the date and can fail. Putting it in the policy would
 * break the policy contract every other category relies on.
 *
 * Order matters: the flag is checked first, so with the flag off the register file is
 * never opened. A missing or corrupted register refuses the sale (fail closed).
 */
public final class GroupBookingGate {

    private final FeatureFlags flags;
    private final ApprovalRegister register;
    private final Clock clock;

    public GroupBookingGate(FeatureFlags flags, ApprovalRegister register, Clock clock) {
        this.flags = Objects.requireNonNull(flags, "flags");
        this.register = Objects.requireNonNull(register, "register");
        this.clock = Objects.requireNonNull(clock, "clock");
    }

    public void check(PatronId group, PerformanceId performance) {
        if (!flags.isEnabled(FeatureFlags.GROUP_BOOKING)) {
            throw new FeatureDisabledException("group booking");
        }
        GroupApproval approval;
        try {
            approval = register.find(group, performance).orElseThrow(
                    () -> new ApprovalRequiredException("No group approval for " + group + " at " + performance));
        } catch (ApprovalRegisterException unreadable) {
            throw new ApprovalRequiredException("Group approval register unreadable, sale refused: "
                    + unreadable.getMessage());
        }
        LocalDate today = LocalDate.now(clock);
        if (!approval.isLiveOn(today)) {
            throw new ApprovalRequiredException("Group approval for " + group + " is revoked or expired");
        }
    }
}
