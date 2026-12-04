# 1. Smells and the SOLID model (Sprint 1)

**Theater Management System** · SE506 · Team: Alan Salam Mohammed, Amanj Shekhmohamed Khdhir

## Change pressures

What the box office told us is likely to change:

| # | Change pressure | Who asks |
| --- | --- | --- |
| P1 | Members get more seats and longer holds than standard patrons | Membership office |
| P2 | Patrons come from the old patron registry, not typed in | IT |
| P3 | The patron should get a confirmation notice | Front of house |
| P4 | A booking goes through check-in and completion; cancel only before check-in | Ushers |
| P5 | Groups (schools) will want big blocks of seats (became CR-01 in Sprint 3) | Outreach office |

## Smells in the Sprint 0 code

| # | Smell | Where (Sprint 0) | Pressure it blocks |
| --- | --- | --- | --- |
| S1 | Hard-coded rule: `if (count > 6)` and `15 minutes` inside `BoxOffice.hold` | `BoxOffice` | P1 |
| S2 | God class: one `BoxOffice` did lookups, rules, storage and printing | `BoxOffice` | all |
| S3 | Status as a plain enum field with `setStatus` | `Booking` | P4: any code could jump to any state |
| S4 | Patron as a `String` name | everywhere | P2: no category, no lookup |
| S5 | Concrete dependencies created with `new` inside the class | `BoxOffice` | P2, P3: nothing can be replaced in a test |

## Before and after

```mermaid
classDiagram
    direction LR
    class BoxOffice_Sprint0 {
        -Map seats
        -List holds
        -List bookings
        +hold(perf, seats, String name)
        +confirm(holdId)
        +freeSeats(perf)
        +print()
    }
```

```mermaid
classDiagram
    class BoxOfficeService {
        +hold(PerformanceId, List~SeatId~, PatronId) SeatHold
        +confirm(HoldId) ConfirmationResult
        +freeSeats(PerformanceId) List~SeatId~
    }
    class PatronPolicy {
        <<interface>>
        +permits(int held, int asked) boolean
        +holdDuration() Duration
    }
    class SeatLimitPolicy
    class GroupPolicy
    class PatronDirectory {
        <<interface>>
        +find(PatronId) Optional~Patron~
    }
    class NotificationSender {
        <<interface>>
        +send(Notice)
    }
    class HoldRepository {
        <<interface>>
    }
    class SeatAvailability
    class Booking
    BoxOfficeService --> PatronPolicy
    BoxOfficeService --> PatronDirectory
    BoxOfficeService --> NotificationSender
    BoxOfficeService --> HoldRepository
    BoxOfficeService --> SeatAvailability
    BoxOfficeService --> Booking
    PatronPolicy <|.. SeatLimitPolicy
    PatronPolicy <|.. GroupPolicy
```

## Responsibilities (SRP)

| Class | One reason to change |
| --- | --- |
| `BoxOfficeService` | The order of steps in a use case |
| `SeatLimitPolicy` / `GroupPolicy` | The limit for one kind of patron (Strategy) |
| `Booking` | The lifecycle rules (State) |
| `SeatAvailability` | What "free" means |
| `TimeWindow` | The half-open time rule |
| `LegacyPatronRegistryAdapter` | The legacy registry's codes |
| `AuditingNotificationSender` | What gets audited |
| `BoxOfficeFrame` | What the clerk sees |

**OCP in practice:** adding the GROUP category (CR-01) was a *new* class, `GroupPolicy`,
plus one line in the composition root. `SeatLimitPolicy` was not edited.

## Where abstraction stopped

- `SeatLimitPolicy` is **one record with two factory methods**, not a `StandardPolicy` and a
  `MemberPolicy` class. They differ only in two numbers; a class each would be a
  hierarchy with no behaviour in it.
- No interface for `SeatAvailability` or `TimeWindow`. They have one implementation, no
  I/O and are fast to test directly. An interface would only add a file.
- No IoC container. One composition root of 40 lines is easier to read than annotations.

## Contracts

`BoxOfficeService.hold(performance, seats, patron)`

| | |
| --- | --- |
| Preconditions | Performance exists; list not empty; patron found and active; every seat exists and is FREE now; policy permits |
| Postconditions | One new `SeatHold`, life `[now, now + policy.holdDuration())`; nothing else changed |
| On failure | An exception naming the reason; **no hold is saved and no seat changes** (test `aRefusedHoldTakesNoSeatsAtAll`) |

`BoxOfficeService.confirm(hold)`

| | |
| --- | --- |
| Preconditions | Hold exists and is live now |
| Postconditions | One CONFIRMED `Booking` stored; hold removed; one notice attempted |
| On notice failure | Booking kept; result says `noticeDelivered = false` |

**Invariants** (class level): see Milestone 1 §2. `Booking` keeps its state private and
has no setter, so invariant 4 cannot be broken from outside.

## An LSP violation we avoided

`PatronPolicy` promises: *never throws, no side effects, `false` for nonsense input.*
A tempting CR-01 design was a `GroupPolicy` that reads the approval file inside
`permits()`:

```java
// NOT DONE: breaks the contract
public boolean permits(int held, int asked) {
    GroupApproval a = register.find(...);     // can throw ApprovalRegisterException
    return a.isLiveOn(LocalDate.now()) && ...; // hidden clock, I/O
}
```

Code written against `PatronPolicy` (the service, the tests) would suddenly get an
exception from a method that promised never to throw. So the approval check went into
its own class, `GroupBookingGate`, and `GroupPolicy` stays a pure rule.
`PatronPolicyTest.everyPolicyAnswersNoToNonsenseInsteadOfThrowing` runs the same
contract test against **every** policy. It caught a real bug: `held + asked` overflowed
for `Integer.MAX_VALUE` (see 03, episode 2).
