package theater;

import java.time.Clock;
import java.time.Instant;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;

/**
 * What a clerk can do at the counter: open a performance, see what is free, hold
 * seats, confirm a hold into a booking, cancel a booking, take a seat out of service.
 *
 * Time comes from a Clock rather than Instant.now() so that the expiry rule can be
 * tested at an exact instant (ADR-001 and acceptance example AC-2).
 *
 * Everything is in memory for the kickoff baseline (ADR-002): a restart loses it all.
 */
public final class BoxOffice {

    private final Clock clock;
    private final HoldPolicy policy;
    private final SeatAvailability availability = new SeatAvailability();
    private final Map<PerformanceId, Performance> performances = new LinkedHashMap<>();
    private final Map<HoldId, SeatHold> holds = new LinkedHashMap<>();
    private final Map<BookingId, Booking> bookings = new LinkedHashMap<>();
    private int sequence;

    public BoxOffice(Clock clock, HoldPolicy policy) {
        this.clock = Objects.requireNonNull(clock, "clock");
        this.policy = Objects.requireNonNull(policy, "policy");
    }

    /** US-01: make a performance and its seating plan available to the counter. */
    public void openPerformance(Performance performance) {
        Objects.requireNonNull(performance, "performance");
        performances.put(performance.id(), performance);
    }

    /**
     * US-02: the seats a patron could take right now.
     *
     * This is a question, not a command. It creates nothing and removes nothing, not
     * even a hold that has just lapsed.
     */
    public List<SeatId> freeSeats(PerformanceId performanceId) {
        Performance performance = require(performanceId);
        return availability.freeSeats(performance, holds.values(), bookings.values(), clock.instant());
    }

    /** US-03: keep seats for a named patron until the hold expires. */
    public SeatHold hold(PerformanceId performanceId, List<SeatId> wanted, String patron) {
        Performance performance = require(performanceId);
        Objects.requireNonNull(patron, "patron");
        if (wanted == null || wanted.isEmpty()) {
            throw new IllegalArgumentException("a hold must cover at least one seat");
        }
        Instant now = clock.instant();

        for (SeatId seatId : wanted) {
            if (!performance.hasSeat(seatId)) {
                throw new UnknownSeatException(seatId);
            }
        }
        List<SeatId> free = availability.freeSeats(performance, holds.values(), bookings.values(), now);
        for (SeatId seatId : wanted) {
            if (!free.contains(seatId)) {
                throw new SeatUnavailableException(seatId);
            }
        }
        int alreadyHeld = seatsHeldBy(patron, performanceId, now);
        if (alreadyHeld + wanted.size() > policy.maxSeatsPerPatron()) {
            throw new PolicyViolationException(
                    patron + " may hold at most " + policy.maxSeatsPerPatron() + " seats for this performance");
        }

        HoldId id = new HoldId("H" + (++sequence));
        SeatHold hold = new SeatHold(id, performanceId, wanted, patron, now, now.plus(policy.holdDuration()));
        holds.put(id, hold);
        return hold;
    }

    /** US-04: turn a live hold into a booking. A lapsed hold cannot be confirmed. */
    public Booking confirm(HoldId holdId) {
        SeatHold hold = holds.get(holdId);
        if (hold == null || !hold.isLiveAt(clock.instant())) {
            throw new HoldNotLiveException(holdId);
        }
        BookingId id = new BookingId("B" + (++sequence));
        Booking booking = new Booking(id, hold.performance(), hold.seats(), hold.patron(), clock.instant());
        bookings.put(id, booking);
        holds.remove(holdId);
        return booking;
    }

    /** US-05: release a booking's seats back to sale. */
    public void cancel(BookingId bookingId) {
        if (bookings.remove(bookingId) == null) {
            throw new IllegalArgumentException("Unknown booking: " + bookingId);
        }
    }

    /** US-06: a damaged seat is never sold. */
    public void takeOutOfService(PerformanceId performanceId, SeatId seatId) {
        require(performanceId).seat(seatId).takeOutOfService();
    }

    /** An unmodifiable snapshot. Callers cannot add or remove holds through it. */
    public List<SeatHold> holds() {
        return List.copyOf(holds.values());
    }

    /** An unmodifiable snapshot. Callers cannot add or remove bookings through it. */
    public List<Booking> bookings() {
        return List.copyOf(bookings.values());
    }

    private int seatsHeldBy(String patron, PerformanceId performanceId, Instant now) {
        int count = 0;
        for (SeatHold hold : holds.values()) {
            if (hold.patron().equals(patron) && hold.performance().equals(performanceId) && hold.isLiveAt(now)) {
                count += hold.seats().size();
            }
        }
        return count;
    }

    private Performance require(PerformanceId performanceId) {
        Performance performance = performances.get(performanceId);
        if (performance == null) {
            throw new UnknownPerformanceException(performanceId);
        }
        return performance;
    }

    /** A small seating plan helper for demonstrations and tests: rows A.. with n seats each. */
    public static List<SeatId> plan(String[] rows, int seatsPerRow) {
        List<SeatId> plan = new ArrayList<>();
        for (String row : rows) {
            for (int number = 1; number <= seatsPerRow; number++) {
                plan.add(SeatId.of(row, number));
            }
        }
        return List.copyOf(plan);
    }
}
