package theater.domain;

/** CR-01: the request needs a feature that is switched off. */
public final class FeatureDisabledException extends BoxOfficeException {

    public FeatureDisabledException(String feature) {
        super("Not available: " + feature + " is switched off");
    }
}
