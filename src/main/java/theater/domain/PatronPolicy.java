package theater.domain;

import java.time.Duration;

/**
 * Strategy: the house rule for one patron category, chosen by category at the counter.
 *
 * Contract every implementation keeps (LSP):
 * - permits never throws and never changes anything; same inputs, same answer;
 * - a negative seatsAlreadyHeld or a seatsRequested below 1 is answered false;
 * - true means only "this many seats is within the limit". It says nothing about whether
 *   the seats are free, or whether an approval exists (that is the GroupBookingGate's job);
 * - holdDuration is always longer than zero.
 */
public interface PatronPolicy {

    boolean permits(int seatsAlreadyHeld, int seatsRequested);

    Duration holdDuration();

    /** The limit in words, for the refusal message a clerk reads out. */
    String describe();
}
