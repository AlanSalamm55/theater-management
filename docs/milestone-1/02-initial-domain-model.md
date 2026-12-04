# 2. Initial domain model

**Theater Management System** · SE506 · Team: Alan Salam Mohammed, Amanj Shekhmohamed Khdhir

## Smell diagnosis (the starting point)

The first sketch was one `BoxOffice` class with a `Map<String, String>` of seat →
status. Four smells:

| Smell | Where | Why it hurts |
| --- | --- | --- |
| Primitive obsession | Seats as `"C5"` strings, status as `"HELD"` | Typos compile; "C5" and "c5" are different seats |
| God class | `BoxOffice` loads plans, holds, books, cancels, prints | Every change touches the same file |
| Temporal coupling | A hold had to be "un-held" by a timer | Forget the timer and the seat is lost forever |
| Hidden time | `Instant.now()` inside the rules | Expiry cannot be tested without sleeping |

## Invariants

1. A seat is never covered by two live claims (holds or active bookings) for the same performance.
2. A hold is live over `[taken, expires)`; at the expiry instant the seat is free again.
3. An out-of-service seat is never held or sold.
4. A booking only moves forward: CONFIRMED → CHECKED_IN → COMPLETED, or CONFIRMED → CANCELLED.
5. Asking which seats are free changes nothing.

## Class diagram

```mermaid
classDiagram
    class Performance {
        -PerformanceId id
        -String title
        -TimeWindow window
        +seats() List~Seat~
        +hasSeat(SeatId) boolean
    }
    class Seat {
        -SeatId id
        -SeatStatus status
        +isInService() boolean
        +takeOutOfService()
    }
    class SeatHold {
        -HoldId id
        -List~SeatId~ seats
        -PatronId patron
        -TimeWindow life
        +isLiveAt(Instant) boolean
        +covers(SeatId) boolean
    }
    class Booking {
        -BookingId id
        -List~SeatId~ seats
        -Phase phase
        +checkIn()
        +cancel()
        +covers(SeatId) boolean
    }
    class TimeWindow {
        <<value>>
        +contains(Instant) boolean
        +overlaps(TimeWindow) boolean
    }
    class SeatAvailability {
        +seatMap(Performance, holds, bookings, Instant) Map
    }
    Performance "1" *-- "many" Seat
    SeatHold --> TimeWindow
    Performance --> TimeWindow
    SeatAvailability ..> SeatHold
    SeatAvailability ..> Booking
```

## Scenario trace

Hamlet, 18 Dec. Rawa (P100, standard) and Dana (P200, member). Clock: 12:00.

**Valid request.** Rawa asks for C5 and C6.
1. `BoxOfficeService.hold` finds the performance and asks `PatronDirectory` for P100 → STANDARD.
2. Both seats exist. `SeatAvailability.seatMap(..., 12:00)` says both FREE.
3. `SeatLimitPolicy.standard().permits(0, 2)` → true.
4. A `SeatHold` H1 is saved with life `[12:00, 12:15)`.
**State after:** 1 hold; C5, C6 HELD; 58 free.

**Conflicting request.** At 12:05 Dana asks for C5.
1–2. Patron found; `seatMap` says C5 is HELD (H1 is live at 12:05).
3. `SeatUnavailableException("Seat C5 is not free")`. Nothing is saved.
**State after:** unchanged: 1 hold, 58 free.
At 12:15 exactly, the same request succeeds (invariant 2; test `aq03`).
