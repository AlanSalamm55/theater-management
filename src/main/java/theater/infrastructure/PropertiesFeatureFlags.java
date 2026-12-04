package theater.infrastructure;

import java.util.Map;
import java.util.Objects;
import java.util.concurrent.ConcurrentHashMap;
import theater.domain.port.FeatureFlags;

/**
 * Flags held as name to true/false, read at the moment of use. set() is the rollback
 * switch: turning group booking off takes effect on the next request, no redeploy.
 */
public final class PropertiesFeatureFlags implements FeatureFlags {

    private final Map<String, Boolean> flags = new ConcurrentHashMap<>();

    public PropertiesFeatureFlags(Map<String, Boolean> initial) {
        flags.putAll(Objects.requireNonNull(initial, "initial"));
    }

    /** Every flag off: the default for a new feature. */
    public static PropertiesFeatureFlags allOff() {
        return new PropertiesFeatureFlags(Map.of());
    }

    public void set(String name, boolean enabled) {
        flags.put(name, enabled);
    }

    @Override
    public boolean isEnabled(String name) {
        return flags.getOrDefault(name, false);
    }
}
