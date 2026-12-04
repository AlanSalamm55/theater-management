package theater.infrastructure;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

import java.util.ArrayList;
import java.util.List;
import org.junit.jupiter.api.Test;
import theater.domain.PatronId;
import theater.domain.port.Notice;
import theater.domain.port.NotificationException;

/** Decorator: the audit lines wrap the real send, in order, and failures still reach the caller. */
class AuditingNotificationSenderTest {

    private static final Notice NOTICE = new Notice(PatronId.of("P100"), "hello");

    private final List<String> lines = new ArrayList<>();

    @Test
    void recordsAttemptThenSendThenSent() {
        AuditingNotificationSender sender = new AuditingNotificationSender(
                n -> lines.add("delivered " + n.recipient()), lines::add);

        sender.send(NOTICE);

        assertEquals(List.of("audit: attempt P100", "delivered P100", "audit: sent P100"), lines);
    }

    @Test
    void recordsAFailureAndRethrowsTheSameException() {
        LogNotificationSender delivery = new LogNotificationSender(line -> { });
        delivery.setFailing(true);
        AuditingNotificationSender sender = new AuditingNotificationSender(delivery, lines::add);

        assertThrows(NotificationException.class, () -> sender.send(NOTICE));

        assertEquals(List.of("audit: attempt P100", "audit: failed P100"), lines);
    }

    @Test
    void anUndeclaredExceptionIsNotRecordedAsADeliveryOutcome() {
        AuditingNotificationSender sender = new AuditingNotificationSender(n -> {
            throw new IllegalStateException("bug");
        }, lines::add);

        assertThrows(IllegalStateException.class, () -> sender.send(NOTICE));

        assertEquals(List.of("audit: attempt P100"), lines);
    }
}
