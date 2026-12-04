package theater;

/** AC-4: the clerk typed an identifier no performance has. */
public final class UnknownPerformanceException extends BoxOfficeException {

    public UnknownPerformanceException(PerformanceId id) {
        super("Unknown performance: " + id);
    }
}
