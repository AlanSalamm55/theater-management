package theater.domain;

import java.util.Objects;

/** The identifier a clerk types to say which performance they are working on. A value, not an entity. */
public record PerformanceId(String value) {

    public PerformanceId {
        Objects.requireNonNull(value, "value");
        if (value.isBlank()) {
            throw new IllegalArgumentException("performance id must not be blank");
        }
    }

    public static PerformanceId of(String value) {
        return new PerformanceId(value.trim());
    }

    @Override
    public String toString() {
        return value;
    }
}
