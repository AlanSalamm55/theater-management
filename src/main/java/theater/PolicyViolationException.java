package theater;

/** A house rule refused the request, such as the limit on seats per patron. */
public final class PolicyViolationException extends BoxOfficeException {

    public PolicyViolationException(String message) {
        super(message);
    }
}
