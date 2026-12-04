# The MVP demonstration

Milestone 2 item 1: a working flow someone else can run from written instructions.

## Run it

```bash
bash scripts/check.sh
java -cp target/classes theater.Milestone1Demo
```

On Windows use Git Bash. If Maven is not on PATH, prefix the first command with
`MVN=/path/to/mvn`.

## What it prints

```text
Performance: Hamlet, 5 December, 10 seats
Free now:          [A1, A2, A3, A4, A5, B1, B2, B3, B4, B5]
After B3 damaged:  [A1, A2, A3, A4, A5, B1, B2, B4, B5]
Held for Amanj:    [A1, A2] until 2026-12-05T18:15:00Z
Free while held:   [A3, A4, A5, B1, B2, B4, B5]
Confirmed:         [A1, A2] for Amanj
Asked again:       [A3, A4, A5, B1, B2, B4, B5]
Bookings: 1, live holds: 0
```

## What each line establishes

| Line | What it shows | Story |
| --- | --- | --- |
| Free now | The seating plan is loaded and every seat starts on sale | US-01 |
| After B3 damaged | A seat out of service is never offered | US-06, AC-3 |
| Held for Amanj | A hold is taken, with an expiry, for a named patron | US-03 |
| Free while held | A live hold removes its seats from the answer | US-02, AC-1 |
| Confirmed | A live hold becomes a booking | US-04 |
| Asked again | Asking is not a command: the same answer, nothing created | US-02, AC-5 |
| Bookings 1, holds 0 | Confirming ends the hold rather than leaving both | US-04 |

The clock is fixed, so the output is identical on every run and on any machine.

## What the MVP does not do

Milestone 2 item 8. It does not take payment, print or email a ticket, or know what a
seat costs. It does not persist anything: a restart loses every hold and booking
(ADR-002). It has no interface beyond this scripted journey, and no users or
permissions, so any clerk can do anything. It handles one auditorium. It does not
sweep expired holds: a lapsed hold stays in the collection and simply stops blocking
its seats, which is visible in the demonstration only indirectly.
