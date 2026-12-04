package theater.domain;

/** The name typed for a patron breaks the name rule (see PatronName). */
public final class InvalidNameException extends BoxOfficeException {

    public InvalidNameException(String message) {
        super(message);
    }
}
