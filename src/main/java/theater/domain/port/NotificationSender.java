package theater.domain.port;

/**
 * The one thing the box office needs from a notification mechanism (ISP): send this.
 * It does not schedule, retry, list templates or read an inbox.
 *
 * Failure policy: a sender that cannot deliver throws NotificationException. The box
 * office makes one attempt, keeps the booking, and tells the clerk delivery failed.
 */
public interface NotificationSender {

    void send(Notice notice);
}
