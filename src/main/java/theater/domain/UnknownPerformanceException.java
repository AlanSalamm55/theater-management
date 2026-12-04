package theater.domain;

/** Asked about a performance the box office has not opened. */
public final class UnknownPerformanceException extends BoxOfficeException {

    public UnknownPerformanceException(PerformanceId id) {
        super("Unknown performance: " + id);
    }
}
