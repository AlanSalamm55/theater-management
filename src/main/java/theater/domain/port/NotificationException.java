package theater.domain.port;

/** The declared, expected delivery failure. Anything else is a programming defect. */
public class NotificationException extends RuntimeException {

    public NotificationException(String message) {
        super(message);
    }
}
