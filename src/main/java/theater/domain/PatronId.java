package theater.domain;

import java.util.Objects;

/** The membership number a patron gives at the counter. A value, not an entity. */
public record PatronId(String value) {

    public PatronId {
        Objects.requireNonNull(value, "value");
        if (value.isBlank()) {
            throw new IllegalArgumentException("patron id must not be blank");
        }
    }

    public static PatronId of(String value) {
        return new PatronId(value.trim());
    }

    @Override
    public String toString() {
        return value;
    }
}
