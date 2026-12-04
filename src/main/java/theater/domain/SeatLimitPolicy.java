package theater.domain;

import java.time.Duration;
import java.util.Objects;

/**
 * Standard and member patrons differ only in two numbers, so one parameterised class
 * serves both. Two near-identical classes would be abstraction for its own sake
 * (Chapter 5.7); a rule that differs in shape gets its own class, like GroupPolicy.
 */
public record SeatLimitPolicy(int maxSeatsPerPerformance, Duration holdDuration) implements PatronPolicy {

    public SeatLimitPolicy {
        Objects.requireNonNull(holdDuration, "holdDuration");
        if (holdDuration.isZero() || holdDuration.isNegative()) {
            throw new IllegalArgumentException("a hold must last longer than zero");
        }
        if (maxSeatsPerPerformance < 1) {
            throw new IllegalArgumentException("maxSeatsPerPerformance must be 1 or more");
        }
    }

    /** Assumption A3: 6 seats a performance, held for 15 minutes. */
    public static SeatLimitPolicy standard() {
        return new SeatLimitPolicy(6, Duration.ofMinutes(15));
    }

    /** Members: 10 seats a performance, held for 30 minutes. */
    public static SeatLimitPolicy member() {
        return new SeatLimitPolicy(10, Duration.ofMinutes(30));
    }

    @Override
    public boolean permits(int seatsAlreadyHeld, int seatsRequested) {
        return seatsAlreadyHeld >= 0 && seatsRequested >= 1
                && seatsRequested <= maxSeatsPerPerformance - seatsAlreadyHeld;   // no overflow
    }

    @Override
    public String describe() {
        return "at most " + maxSeatsPerPerformance + " seats per performance";
    }
}
