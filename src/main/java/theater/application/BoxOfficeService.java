package theater.application;

import java.time.Clock;
import java.time.Instant;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Optional;
import theater.domain.Booking;
import theater.domain.BookingId;
import theater.domain.HoldId;
import theater.domain.HoldNotLiveException;
import theater.domain.Patron;
import theater.domain.PatronCategory;
import theater.domain.PatronId;
import theater.domain.PatronNotFoundException;
import theater.domain.PatronPolicy;
import theater.domain.Performance;
import theater.domain.PerformanceId;
import theater.domain.PolicyViolationException;
import theater.domain.SeatAvailability;
import theater.domain.SeatHold;
import theater.domain.SeatId;
import theater.domain.SeatState;
import theater.domain.SeatUnavailableException;
import theater.domain.TimeWindow;
import theater.domain.UnknownBookingException;
import theater.domain.UnknownPerformanceException;
import theater.domain.UnknownSeatException;
import theater.domain.port.BookingRepository;
import theater.domain.port.HoldRepository;
import theater.domain.port.Notice;
import theater.domain.port.NotificationException;
import theater.domain.port.NotificationSender;
import theater.domain.port.PatronDirectory;
import theater.domain.port.PerformanceRepository;

/**
 * The box office use cases, US-01 to US-08. It coordinates; it does not own the rules.
 * Limits live in the PatronPolicy strategies, the lifecycle in Booking, availability in
 * SeatAvailability, and everything outside the process behind a port. Every
 * collaborator arrives through the constructor (see ui.CompositionRoot).
 */
public final class BoxOfficeService {

    private final Clock clock;
    private final PerformanceRepository performances;
    private final HoldRepository holds;
    private final BookingRepository bookings;
    private final PatronDirectory patrons;
    private final Map<PatronCategory, PatronPolicy> policies;
    private final GroupBookingGate groupGate;
    private final NotificationSender notifications;
    private final SeatAvailability availability = new SeatAvailability();
    private int sequence;

    public BoxOfficeService(Clock clock, PerformanceRepository performances, HoldRepository holds,
                            BookingRepository bookings, PatronDirectory patrons,
                            Map<PatronCategory, PatronPolicy> policies, GroupBookingGate groupGate,
                            NotificationSender notifications) {
        this.clock = Objects.requireNonNull(clock, "clock");
        this.performances = Objects.requireNonNull(performances, "performances");
        this.holds = Objects.requireNonNull(holds, "holds");
        this.bookings = Objects.requireNonNull(bookings, "bookings");
        this.patrons = Objects.requireNonNull(patrons, "patrons");
        this.groupGate = Objects.requireNonNull(groupGate, "groupGate");
        this.notifications = Objects.requireNonNull(notifications, "notifications");
        Objects.requireNonNull(policies, "policies");
        for (PatronCategory category : PatronCategory.values()) {
            if (!policies.containsKey(category)) {
                throw new IllegalArgumentException("No policy for patron category " + category);
            }
        }
        this.policies = new EnumMap<>(policies);
    }

    /** US-01: make a performance and its seating plan available to the counter. */
    public void openPerformance(Performance performance) {
        performances.save(Objects.requireNonNull(performance, "performance"));
    }

    public List<Performance> performances() {
        return performances.all();
    }

    /** US-02: the seats a patron could take right now. A question: it changes nothing. */
    public List<SeatId> freeSeats(PerformanceId performanceId) {
        return seatMap(performanceId).entrySet().stream()
                .filter(e -> e.getValue() == SeatState.FREE)
                .map(Map.Entry::getKey)
                .sorted(java.util.Comparator.comparing(SeatId::row).thenComparingInt(SeatId::number))
                .toList();
    }

    /** US-02 for the seat picture: every seat and its state. Also a question. */
    public Map<SeatId, SeatState> seatMap(PerformanceId performanceId) {
        return availability.seatMap(require(performanceId), holds.all(), bookings.all(), clock.instant());
    }

    /** US-03: keep seats for a patron until the hold expires. */
    public SeatHold hold(PerformanceId performanceId, List<SeatId> wanted, PatronId patronId) {
        Performance performance = require(performanceId);
        if (wanted == null || wanted.isEmpty()) {
            throw new IllegalArgumentException("a hold must cover at least one seat");
        }
        Patron patron = patrons.find(patronId).orElseThrow(() -> new PatronNotFoundException(patronId));
        Instant now = clock.instant();

        for (SeatId seatId : wanted) {
            if (!performance.hasSeat(seatId)) {
                throw new UnknownSeatException(seatId);
            }
        }
        Map<SeatId, SeatState> map = availability.seatMap(performance, holds.all(), bookings.all(), now);
        for (SeatId seatId : wanted) {
            if (map.get(seatId) != SeatState.FREE) {
                throw new SeatUnavailableException(seatId);
            }
        }
        PatronPolicy policy = policies.get(patron.category());
        int alreadyHeld = seatsTakenBy(patronId, performanceId, now);
        if (!policy.permits(alreadyHeld, wanted.size())) {
            throw new PolicyViolationException(patron.category() + " patrons may hold " + policy.describe());
        }
        if (patron.category() == PatronCategory.GROUP) {
            groupGate.check(patronId, performanceId);
        }

        SeatHold hold = new SeatHold(new HoldId("H" + (++sequence)), performanceId, wanted, patronId,
                TimeWindow.lasting(now, policy.holdDuration()));
        holds.save(hold);
        return hold;
    }

    /**
     * The walk-up sale: the customer is paying now, so hold and confirm in one step.
     * Same rules as hold() then confirm(); if the hold is refused nothing is stored.
     */
    public ConfirmationResult sell(PerformanceId performanceId, List<SeatId> wanted, PatronId patronId) {
        return confirm(hold(performanceId, wanted, patronId).id());
    }

    /** What a patron of this type may do, in words a clerk can read out. */
    public String privilegesOf(PatronCategory category) {
        PatronPolicy policy = policies.get(category);
        return policy.describe() + "; reservations last " + readable(policy.holdDuration());
    }

    private static String readable(java.time.Duration d) {
        return d.toHours() >= 24 ? d.toDays() + (d.toDays() == 1 ? " day" : " days")
                : d.toHours() >= 1 ? d.toHours() + " h" : d.toMinutes() + " min";
    }

    /** Who is this customer? Empty if unknown or lapsed; DirectoryException if the registry is down. */
    public Optional<Patron> patron(PatronId patronId) {
        return patrons.find(patronId);
    }

    /** Who bought this seat? The active (not cancelled) booking covering it, if any. A question. */
    public Optional<Booking> bookingOn(PerformanceId performanceId, SeatId seatId) {
        return bookings.all().stream()
                .filter(b -> b.performance().equals(performanceId) && b.covers(seatId))
                .findFirst();
    }

    /** Who is holding this seat right now? The live hold covering it, if any. A question. */
    public Optional<SeatHold> liveHoldOn(PerformanceId performanceId, SeatId seatId) {
        Instant now = clock.instant();
        return holds.all().stream()
                .filter(h -> h.performance().equals(performanceId) && h.isLiveAt(now) && h.covers(seatId))
                .findFirst();
    }

    /** Give held seats back before the hold expires. */
    public void releaseHold(HoldId holdId) {
        holds.find(holdId).orElseThrow(() -> new HoldNotLiveException(holdId));
        holds.remove(holdId);
    }

    /**
     * US-04: turn a live hold into a booking, then tell the patron.
     *
     * The booking is stored before the notice is sent. One attempt, no hidden retry. If
     * the declared NotificationException comes back, the booking stays and the result
     * says the notice failed. Any other exception is a defect and is not swallowed.
     */
    public ConfirmationResult confirm(HoldId holdId) {
        SeatHold hold = holds.find(holdId)
                .filter(h -> h.isLiveAt(clock.instant()))
                .orElseThrow(() -> new HoldNotLiveException(holdId));
        Booking booking = new Booking(new BookingId("B" + (++sequence)), hold.performance(), hold.seats(),
                hold.patron(), clock.instant());
        bookings.save(booking);
        holds.remove(holdId);
        try {
            notifications.send(new Notice(booking.patron(),
                    "Your booking " + booking.id() + " for " + hold.performance() + " is confirmed: seats "
                            + booking.seats()));
            return new ConfirmationResult(booking, true);
        } catch (NotificationException failed) {
            return new ConfirmationResult(booking, false);
        }
    }

    /** US-05: release a booking's seats. Allowed only before check-in (see Booking). */
    public void cancel(BookingId bookingId) {
        requireBooking(bookingId).cancel();
    }

    /** US-07: the patron arrived and the ticket was scanned. */
    public void checkIn(BookingId bookingId) {
        requireBooking(bookingId).checkIn();
    }

    /** US-08: the performance is over for this booking. */
    public void complete(BookingId bookingId) {
        requireBooking(bookingId).complete();
    }

    /** US-06: a damaged seat is never sold. */
    public void takeOutOfService(PerformanceId performanceId, SeatId seatId) {
        require(performanceId).seat(seatId).takeOutOfService();
    }

    /** An unmodifiable snapshot. Callers cannot add or remove holds through it. */
    public List<SeatHold> holds() {
        return holds.all();
    }

    /** Only the holds still blocking seats right now. Lapsed holds stay stored but are not offered. */
    public List<SeatHold> liveHolds() {
        Instant now = clock.instant();
        return holds.all().stream().filter(h -> h.isLiveAt(now)).toList();
    }

    /** An unmodifiable snapshot. Callers cannot add or remove bookings through it. */
    public List<Booking> bookings() {
        return bookings.all();
    }

    private int seatsTakenBy(PatronId patron, PerformanceId performance, Instant now) {
        int held = holds.all().stream()
                .filter(h -> h.patron().equals(patron) && h.performance().equals(performance) && h.isLiveAt(now))
                .mapToInt(h -> h.seats().size()).sum();
        int booked = bookings.all().stream()
                .filter(b -> b.patron().equals(patron) && b.performance().equals(performance))
                .filter(b -> b.status().holdsSeats())
                .mapToInt(b -> b.seats().size()).sum();
        return held + booked;
    }

    private Performance require(PerformanceId id) {
        return performances.find(id).orElseThrow(() -> new UnknownPerformanceException(id));
    }

    private Booking requireBooking(BookingId id) {
        return bookings.find(id).orElseThrow(() -> new UnknownBookingException(id));
    }
}
