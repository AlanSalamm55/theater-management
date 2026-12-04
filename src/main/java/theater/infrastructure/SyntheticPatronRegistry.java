package theater.infrastructure;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * A map-backed stand-in for the registry, with synthetic patrons only. switchOff()
 * makes every lookup fail, so the outage path can be shown in the GUI and in tests.
 */
public final class SyntheticPatronRegistry implements LegacyPatronRegistry {

    private final Map<String, Row> rows = new LinkedHashMap<>();
    private boolean down;

    public SyntheticPatronRegistry add(String code, String name, String tier, String status) {
        rows.put(code, new Row(code, name, tier, status));
        return this;
    }

    public void switchOff() {
        down = true;
    }

    public void switchOn() {
        down = false;
    }

    /** Every card number in the registry, for the demo's customer list. */
    public List<String> codes() {
        return List.copyOf(rows.keySet());
    }

    @Override
    public Row lookup(String code) {
        if (down) {
            throw new RegistryFailure("registry offline");
        }
        return rows.get(code);
    }

    /** The patrons the demo and the GUI use. */
    public static SyntheticPatronRegistry sample() {
        return new SyntheticPatronRegistry()
                .add("P100", "Rawa Ahmed", "S", "A")
                .add("P200", "Dana Karim", "M", "A")
                .add("P300", "Erbil Drama School", "G", "A")
                .add("P400", "Lapsed Member", "M", "X")
                .add("P500", "Bad Data Row", "Q", "A");
    }
}
