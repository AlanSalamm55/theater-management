package theater.domain;

import java.time.Duration;

/**
 * CR-01: a group may have one hold or booking per performance, of up to 40 seats, and
 * the hold lasts a day so the organiser can collect payment. Added as a new class; the
 * existing policies were not edited.
 */
public final class GroupPolicy implements PatronPolicy {

    public static final int MAX_SEATS = 40;

    @Override
    public boolean permits(int seatsAlreadyHeld, int seatsRequested) {
        return seatsAlreadyHeld == 0 && seatsRequested >= 1 && seatsRequested <= MAX_SEATS;
    }

    @Override
    public Duration holdDuration() {
        return Duration.ofDays(1);
    }

    @Override
    public String describe() {
        return "one group block of at most " + MAX_SEATS + " seats per performance";
    }
}
