package theater.domain;

/** No active patron with this id in the patron registry. */
public final class PatronNotFoundException extends BoxOfficeException {

    public PatronNotFoundException(PatronId id) {
        super("No active patron with id " + id);
    }
}
