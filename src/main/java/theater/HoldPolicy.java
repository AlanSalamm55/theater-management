package theater;

import java.time.Duration;
import java.util.Objects;

/**
 * The house rules about holding seats, in one place so they can be changed without
 * touching the box office.
 *
 * Defaults are assumptions A2 and A3 of the vision: a hold lasts 15 minutes, and one
 * patron may hold at most 6 seats for a performance.
 */
public record HoldPolicy(Duration holdDuration, int maxSeatsPerPatron) {

    public HoldPolicy {
        Objects.requireNonNull(holdDuration, "holdDuration");
        if (holdDuration.isZero() || holdDuration.isNegative()) {
            throw new IllegalArgumentException("a hold must last longer than zero");
        }
        if (maxSeatsPerPatron < 1) {
            throw new IllegalArgumentException("maxSeatsPerPatron must be 1 or more");
        }
    }

    public static HoldPolicy houseDefault() {
        return new HoldPolicy(Duration.ofMinutes(15), 6);
    }
}
