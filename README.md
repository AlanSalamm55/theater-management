# Theater Management System

SE506 Object Oriented Development and Agile Practices, University of Kurdistan Hewlêr.
Team: **Alan Salam Mohammed** and **Amanj Shexmohammed**.

A box office clerk can see which seats are free for a performance, hold them for a
named patron while the patron decides, and confirm the sale, **without the same seat
ever being sold twice**.

## Run it

Needs JDK 17 and Maven 3.9. On Windows use Git Bash for the gate.

```bash
bash scripts/check.sh                          # the gate: layer rules, build, 107 tests, jar
java -jar target/theater-management.jar        # the Swing box office window
java -jar target/theater-management.jar --console   # a scripted run, no window
```

`--approvals <file>` points the app at another group approval CSV
(default `config/group-approvals.csv`).

### Things to try in the window

| Do this | You should see |
| --- | --- |
| Patron `P100`, click C5 and C6, **Hold picked seats** | Seats turn amber; hold appears in the Holds tab |
| Patron `P200`, try C5 | Refused: "Seat C5 is not free" |
| Holds tab, **Confirm** | Seats turn red; audit lines and the notice in the log |
| Bookings tab, **Check in**, then **Cancel** | Cancel refused: "Cannot cancel a CHECKED_IN booking" |
| Patron `P300` (a school), hold 10 seats | Refused: group booking is switched off |
| Tick **Group booking flag**, try again on Hamlet | Held for 1 day (approved in the CSV) |
| Same on Macbeth | Refused: approval revoked |
| Tick **Notices fail**, confirm a hold | Booking kept, warning that the notice was not sent |
| Tick **Registry down**, hold anything | Refused: patron registry unavailable |

Sample patrons: P100 standard, P200 member, P300 group, P400 lapsed, P500 corrupted row.

## How it is built

```
theater.ui              Swing window, console demo, CompositionRoot (wires everything)
theater.application     BoxOfficeService (use cases), GroupBookingGate (CR-01)
theater.domain          entities, value objects, policies, rules
theater.domain.port     interfaces the domain needs (storage, patrons, notices, approvals, flags)
theater.infrastructure  in-memory storage, legacy registry adapter, CSV register, audit decorator
```

Arrows point inward: `ui → application → domain ← infrastructure`. Checked by the gate.

| Principle / pattern | Where |
| --- | --- |
| Strategy | `PatronPolicy`: `SeatLimitPolicy.standard()/member()`, `GroupPolicy` |
| State | `Booking` (private `Phase` enum, no setter) |
| Adapter | `LegacyPatronRegistryAdapter` |
| Decorator | `AuditingNotificationSender` |
| DIP / ISP | narrow ports in `domain.port`, constructor injection, one composition root |
| Feature flag | `group.booking.enabled`, default off, fails closed |

## Documents

| Milestone | Folder |
| --- | --- |
| 1 · Sprint 0: vision, domain model, backlog, wireframes, DoD | [docs/milestone-1](docs/milestone-1) |
| 2 · Sprint 1: smells and SOLID, ports and DIP, TDD and doubles, retro | [docs/milestone-2](docs/milestone-2) |
| 3 · Sprint 2: Adapter, Strategy and State, layers, retro | [docs/milestone-3](docs/milestone-3), [ADR-001](docs/ADR-001-layered-architecture.md) |
| 4 · Sprint 3: legacy code, flow metrics, CR-01 flag and CI/CD, retro | [docs/milestone-4](docs/milestone-4), [ADR-002](docs/ADR-002-injected-change-and-flag.md) |

Also: [CHANGELOG.md](CHANGELOG.md) (what changed and why, in plain words),
[docs/AI-ASSISTANCE.md](docs/AI-ASSISTANCE.md), [docs/evidence](docs/evidence) (build logs),
[docs/archive](docs/archive) (the 27 Nov first drafts).

## Honest status

Done and checked locally: all code, 107 passing tests, the gate, the jar, the window.

Still needs the team (marked **[TEAM]** in the docs):
real hours in the capacity tables, real PR reviews, real retrospectives, flow metrics
from a real board, and the link to the first green GitHub Actions run.
