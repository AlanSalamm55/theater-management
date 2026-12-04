package theater.domain;

/** CR-01: a group request without a live approval record. Fail closed. */
public final class ApprovalRequiredException extends BoxOfficeException {

    public ApprovalRequiredException(String message) {
        super(message);
    }
}
