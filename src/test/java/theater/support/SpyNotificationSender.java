package theater.support;

import java.util.ArrayList;
import java.util.List;
import theater.domain.port.Notice;
import theater.domain.port.NotificationSender;

/** Spy: records every notice it is asked to send, so a test can check payload and count. */
public final class SpyNotificationSender implements NotificationSender {

    private final List<Notice> sent = new ArrayList<>();

    @Override
    public void send(Notice notice) {
        sent.add(notice);
    }

    public List<Notice> sent() {
        return List.copyOf(sent);
    }
}
