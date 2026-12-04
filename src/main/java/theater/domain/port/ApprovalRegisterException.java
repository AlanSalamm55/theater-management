package theater.domain.port;

/** The approval register is missing or corrupted. Callers fail closed: no group sale. */
public class ApprovalRegisterException extends RuntimeException {

    public ApprovalRegisterException(String message) {
        super(message);
    }

    public ApprovalRegisterException(String message, Throwable cause) {
        super(message, cause);
    }
}
