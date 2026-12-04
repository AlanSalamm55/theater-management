package theater;

import java.time.Duration;
import java.time.Instant;
import java.util.Objects;

/**
 * A half-open interval of time: the start instant is inside it, the end instant is
 * not (assumption A5).
 *
 * The rule lives here once. A performance's running time and a hold's lifetime are
 * both windows, and before this type existed each wrote the comparison out for
 * itself, which is two places for an off-by-one to hide.
 */
public record TimeWindow(Instant start, Instant end) {

    public TimeWindow {
        Objects.requireNonNull(start, "start");
        Objects.requireNonNull(end, "end");
        if (!end.isAfter(start)) {
            throw new IllegalArgumentException("a time window must end after it starts");
        }
    }

    public static TimeWindow of(Instant start, Instant end) {
        return new TimeWindow(start, end);
    }

    public static TimeWindow lasting(Instant start, Duration length) {
        return new TimeWindow(start, start.plus(length));
    }

    /** True from the start instant up to, but not including, the end instant. */
    public boolean contains(Instant moment) {
        return !moment.isBefore(start) && moment.isBefore(end);
    }

    public Duration length() {
        return Duration.between(start, end);
    }
}
