package theater;

import java.time.Clock;
import java.time.Duration;
import java.time.Instant;
import java.time.ZoneId;
import java.time.ZoneOffset;

/**
 * A hand-written test double for time.
 *
 * Written rather than mocked: the only behaviour we need to control is what instant
 * it is, and a four-line clock reads better in a test than a stubbed static call.
 * Using the real clock would make AC-2, which is about the exact instant a hold
 * expires, impossible to state.
 */
final class MutableClock extends Clock {

    private final ZoneId zone;
    private Instant now;

    MutableClock(Instant start) {
        this(start, ZoneOffset.UTC);
    }

    private MutableClock(Instant start, ZoneId zone) {
        this.now = start;
        this.zone = zone;
    }

    @Override
    public Instant instant() {
        return now;
    }

    @Override
    public ZoneId getZone() {
        return zone;
    }

    @Override
    public Clock withZone(ZoneId other) {
        return new MutableClock(now, other);
    }

    void advanceBy(Duration amount) {
        now = now.plus(amount);
    }

    void setTo(Instant moment) {
        now = moment;
    }
}
