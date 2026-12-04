package theater.infrastructure;

import java.util.Objects;
import java.util.function.Consumer;
import theater.domain.port.Notice;
import theater.domain.port.NotificationException;
import theater.domain.port.NotificationSender;

/**
 * Decorator: is a NotificationSender, holds a NotificationSender, and records an audit
 * line around each delegated call. The box office does not know it is there.
 *
 * Order: attempt, then delegate, then sent or failed. The declared failure is recorded
 * and rethrown unchanged, so the failure policy upstream still sees it. Anything else
 * passes through unrecorded: it is a defect, not a delivery outcome.
 */
public final class AuditingNotificationSender implements NotificationSender {

    private final NotificationSender delegate;
    private final Consumer<String> audit;

    public AuditingNotificationSender(NotificationSender delegate, Consumer<String> audit) {
        this.delegate = Objects.requireNonNull(delegate, "delegate");
        this.audit = Objects.requireNonNull(audit, "audit");
    }

    @Override
    public void send(Notice notice) {
        audit.accept("audit: attempt " + notice.recipient());
        try {
            delegate.send(notice);
        } catch (NotificationException failure) {
            audit.accept("audit: failed " + notice.recipient());
            throw failure;
        }
        audit.accept("audit: sent " + notice.recipient());
    }
}
