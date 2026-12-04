package theater.domain.port;

/** The patron registry could not give a trustworthy answer: an outage or corrupted data. */
public class DirectoryException extends RuntimeException {

    public DirectoryException(String message) {
        super(message);
    }

    public DirectoryException(String message, Throwable cause) {
        super(message, cause);
    }
}
