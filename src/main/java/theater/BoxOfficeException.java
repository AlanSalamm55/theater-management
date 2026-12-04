package theater;

/** Every refusal the domain makes on purpose. */
public abstract class BoxOfficeException extends RuntimeException {

    protected BoxOfficeException(String message) {
        super(message);
    }
}
