package theater;

import java.util.Objects;

/** Identifies one hold. Typed so a hold id can never be passed where a booking id belongs. */
public record HoldId(String value) {

    public HoldId {
        Objects.requireNonNull(value, "value");
    }

    @Override
    public String toString() {
        return value;
    }
}
