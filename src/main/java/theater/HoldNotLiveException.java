package theater;

/** The hold has lapsed, or never existed, so it cannot be confirmed. */
public final class HoldNotLiveException extends BoxOfficeException {

    public HoldNotLiveException(HoldId id) {
        super("Hold is not live: " + id);
    }
}
