package theater.domain;

import java.util.Objects;

/** Identifies one hold. Issued by the box office, never typed by a clerk. A value, not an entity. */
public record HoldId(String value) {

    public HoldId {
        Objects.requireNonNull(value, "value");
        if (value.isBlank()) {
            throw new IllegalArgumentException("hold id must not be blank");
        }
    }

    public static HoldId of(String value) {
        return new HoldId(value.trim());
    }

    @Override
    public String toString() {
        return value;
    }
}
