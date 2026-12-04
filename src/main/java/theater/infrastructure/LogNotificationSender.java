package theater.infrastructure;

import java.util.Objects;
import java.util.function.Consumer;
import theater.domain.port.Notice;
import theater.domain.port.NotificationException;
import theater.domain.port.NotificationSender;

/**
 * Delivers a notice by handing its text to a listener: the GUI's activity log, or
 * System.out in the console demo. failNextSends lets the demo show the failure policy.
 */
public final class LogNotificationSender implements NotificationSender {

    private final Consumer<String> listener;
    private boolean failing;

    public LogNotificationSender(Consumer<String> listener) {
        this.listener = Objects.requireNonNull(listener, "listener");
    }

    public void setFailing(boolean failing) {
        this.failing = failing;
    }

    @Override
    public void send(Notice notice) {
        if (failing) {
            throw new NotificationException("mail gateway refused the notice for " + notice.recipient());
        }
        listener.accept("Notice to " + notice.recipient() + ": " + notice.text());
    }
}
