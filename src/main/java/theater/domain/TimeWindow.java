package theater.domain;

import java.time.Duration;
import java.time.Instant;
import java.util.Objects;

/**
 * A half-open interval of time: the start instant is inside it, the end instant is not.
 *
 * The rule lives here once. A performance's running time and a hold's lifetime are
 * both windows, so an off-by-one can only hide in one place.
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

    /** Two half-open windows overlap only if each starts before the other ends. */
    public boolean overlaps(TimeWindow other) {
        return start.isBefore(other.end) && other.start.isBefore(end);
    }

    public Duration length() {
        return Duration.between(start, end);
    }
}
