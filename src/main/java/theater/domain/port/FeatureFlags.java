package theater.domain.port;

/** Configuration switches read at the moment of use, so a flag can change without a redeploy. */
public interface FeatureFlags {

    String GROUP_BOOKING = "group.booking.enabled";

    /** An unknown flag is off. */
    boolean isEnabled(String name);
}
