package theater.domain;

/** Every refusal the box office makes on purpose. The message is meant for the clerk. */
public abstract class BoxOfficeException extends RuntimeException {

    protected BoxOfficeException(String message) {
        super(message);
    }
}
