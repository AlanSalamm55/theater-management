# Object-oriented and SOLID choices

Milestone 2 item 4. Short, and about this code rather than about the principles.

**Single responsibility.** `SeatAvailability` answers one question and changes
nothing. `BoxOffice` carries out commands. Splitting them is what makes AC-5 easy to
state: the class that answers the question has no way to create a hold.

**A hold is an object, not a state.** `SeatHold` owns the patron and the lifetime;
`Seat` owns only whether it can be sold at all. ADR-001 records why. The alternative,
a `HELD` value in `SeatStatus`, would have forced a background sweep to clear holds on
time, and a sweep that rewrites domain state is much harder to test than a comparison.

**Dependency inversion, in the one place it earns its keep.** `BoxOffice` takes a
`java.time.Clock` rather than calling `Instant.now()`. Time is the dependency this
domain actually has, and injecting it is what makes AC-2 expressible at all. We did
not inject a repository: storage is in memory by decision (ADR-002), and an interface
with one implementation and no second caller would be ceremony. That is Chapter 10's
work, and we will record the decision when it arrives.

**Value objects over strings.** `SeatId`, `PerformanceId`, `HoldId` and `BookingId`
are records, so a hold id cannot be passed where a booking id is expected. `TimeWindow`
holds the half-open rule once; before we extracted it, the same comparison appeared in
two classes, and one of them had it wrong.

**Encapsulation.** Every collection handed out is an unmodifiable snapshot
(`List.copyOf`). `SnapshotSafetyTest` fails if someone returns the live collection, so
the rule is enforced by a test and not only by habit.

**Where we declined.** No Strategy for the hold policy: `HoldPolicy` is a record with
two values and one caller, and a strategy interface would add a type without removing
a conditional. If the house later prices holds differently per performance, that is
when the pattern earns its place, and Milestone 3 is where we are asked to show one
used and one declined.
