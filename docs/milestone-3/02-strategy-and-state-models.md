# 2. Strategy and State

**Theater Management System** · SE506 · Team: Alan Salam Mohammed, Amanj Shekhmohamed Khdhir

## Strategy vs State: which is which

| | Strategy: `PatronPolicy` | State: `Booking` phases |
| --- | --- | --- |
| Question | *Which rule applies to this patron?* | *What may happen to this booking now?* |
| Chosen by | The composition root, by category | The object itself, after each action |
| Changes over time? | No: a patron keeps one policy | Yes: each action can move to a new state |
| Who knows the others? | Strategies never know each other | Each state knows which state comes next |

## Strategy

`PatronPolicy` with `SeatLimitPolicy.standard()` (6 seats, 15 min),
`SeatLimitPolicy.member()` (10, 30 min) and `GroupPolicy` (one block up to 40, 1 day).
`BoxOfficeService` holds a `Map<PatronCategory, PatronPolicy>` and refuses to start if a
category is missing.

## State: transition table

| From \ action | `checkIn()` | `complete()` | `cancel()` |
| --- | --- | --- | --- |
| **CONFIRMED** | → CHECKED_IN | refused | → CANCELLED |
| **CHECKED_IN** | refused | → COMPLETED | refused |
| **COMPLETED** *(terminal)* | refused | refused | refused |
| **CANCELLED** *(terminal)* | refused | refused | refused |

Rules:
- **No setter.** `Booking` has no `setStatus`. The only way to change state is an action.
- **A refused action leaves the state unchanged** and throws `IllegalStateException`
  naming the state ("Cannot cancel a CHECKED_IN booking").
- **Terminal states refuse everything.**
- A CANCELLED booking no longer covers its seats, so they are free again.

```mermaid
stateDiagram-v2
    [*] --> CONFIRMED : confirm(hold)
    CONFIRMED --> CHECKED_IN : checkIn()
    CONFIRMED --> CANCELLED : cancel()
    CHECKED_IN --> COMPLETED : complete()
    COMPLETED --> [*]
    CANCELLED --> [*]
```

Implementation: a private enum `Phase` inside `Booking`. Each constant overrides only
the actions it allows; the default for every action throws. A new state is one new
constant, and the compiler shows every place to decide.

## Transition tests (AAA)

`BookingLifecycleTest` has one row per cell of the table: 3 allowed + 9 refused = 12.

```java
@ParameterizedTest(name = "{0} --{1}--> refused")
@CsvSource({"CONFIRMED, complete", "CHECKED_IN, cancel", "CANCELLED, checkIn", ...})
void refusedTransitionsThrowAndLeaveTheStateUnchanged(BookingStatus from, String action) {
    Booking booking = bookingIn(from);                                     // Arrange
    assertThrows(IllegalStateException.class, () -> apply(booking, action)); // Act
    assertEquals(from, booking.status());                                  // Assert
}
```

## Observer and Command: a note

- **Observer** would fit "tell the bar staff and the usher when a booking changes". Today
  there is one listener (the notice), so a direct call is clearer. *Revisit when* a
  second listener appears.
- **Command** would fit an undo button or a queue of counter actions. The GUI already
  sends every action through one `attempt(...)` method, which is close to a command
  runner. *Revisit if* the clerk needs undo.
