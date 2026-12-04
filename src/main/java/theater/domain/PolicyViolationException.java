package theater.domain;

/** The request breaks the house rule for this patron category. */
public final class PolicyViolationException extends BoxOfficeException {

    public PolicyViolationException(String message) {
        super(message);
    }
}
