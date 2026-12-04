# One red, green, refactor sequence

Milestone 2 item 3 asks for one recorded cycle from our own code. This is that cycle,
with the build logs it produced in `docs/evidence/`.

## Red

The rule under test was AC-2: at the exact instant a hold expires, the seat is free
again. The test was written before the rule existed in its correct form:

```java
boxOffice.hold(TONIGHT, List.of(SeatId.of("A", 3)), "Rawa");
clock.advanceBy(Duration.ofMinutes(15));          // the expiry instant, exactly
assertTrue(boxOffice.freeSeats(TONIGHT).contains(SeatId.of("A", 3)));
```

The first implementation of `SeatHold.isLiveAt` treated the end of the hold as
inclusive, which is the obvious reading and the wrong one:

```java
return !moment.isBefore(takenAt) && !moment.isAfter(expiresAt);
```

`mvn verify` then failed, and failed for the intended reason, not for a compilation
or setup error. From `evidence/tdd-01-red.log`:

```text
[ERROR] theater.FreeSeatsTest.seatIsFreeAtTheInstantTheHoldExpires <<< FAILURE!
org.opentest4j.AssertionFailedError: the hold ended at this instant ==> expected: <true> but was: <false>
[ERROR] Tests run: 12, Failures: 1, Errors: 0, Skipped: 0
[INFO] BUILD FAILURE
```

## Green

One change, to the half-open form the vision assumes (A5):

```java
return !moment.isBefore(takenAt) && moment.isBefore(expiresAt);
```

From `evidence/tdd-02-green.log`:

```text
[INFO] Tests run: 12, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

## Refactor

With the tests green, the duplication was visible: `Performance.runsAt` and
`SeatHold.isLiveAt` each wrote out the same half-open comparison, so the rule had two
places to be wrong in. We extracted `TimeWindow`, a value object holding the rule
once, and made both callers delegate to it. No test changed.

From `evidence/tdd-03-refactor.log`:

```text
[INFO] Tests run: 12, Failures: 0, Errors: 0, Skipped: 0
[INFO] BUILD SUCCESS
```

The demonstration was run again on the refactored code and printed the same output,
which is the behavioural check that the move changed nothing.

## What this sequence does not show

It shows one rule, found by one test. It does not show that the other eleven tests
were written test-first; several were written against code that already existed.
