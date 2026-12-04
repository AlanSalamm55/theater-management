package theater;

import java.util.Objects;

/** The identifier a clerk types to say which performance they are working on. */
public record PerformanceId(String value) {

    public PerformanceId {
        Objects.requireNonNull(value, "value");
        if (value.isBlank()) {
            throw new IllegalArgumentException("performance id must not be blank");
        }
    }

    public static PerformanceId of(String value) {
        return new PerformanceId(value);
    }

    @Override
    public String toString() {
        return value;
    }
}
