# Theater Management System

SE506 Object Oriented Development and Agile Practices, University of Kurdistan Hewlêr.
Team: **Alan Salam Mohammed** and **Amanj Shekhmohamed Khdhir**.

A box office clerk can see which seats are free for a performance, hold them for a
named patron while the patron decides, and confirm the sale, **without the same seat
ever being sold twice**.

## Run it

Needs JDK 17 and Maven 3.9. On Windows use Git Bash for the gate.

```bash
bash scripts/check.sh                          # the gate: layer rules, build, 150 tests, jar
java -jar target/theater-management.jar        # the Swing box office window
java -jar target/theater-management.jar --console   # a scripted run, no window
```

`--approvals <file>` points the app at another group approval CSV
(default `config/group-approvals.csv`).

### Using the window (how a sale works)

1. **Show:** pick the performance (Hamlet or Macbeth).
2. **Customer:** pick them from the list (name, type, card number), type a card number,
   or press **Add patron**: type a name and choose Standard, Member or Group. The dialog
   shows what that type may do. They get their own card (C1, C2, ...).
   For someone who just wants a ticket, press **Walk-in**: name optional, standard, own card (W1, W2, ...).
   Names must start with a letter and use only letters, digits, spaces, `'`, `-` and `.`.
3. **Seats:** click the green seats they want; they turn blue.
4. **Sell to customer:** the seats turn red and the ticket appears under *Sold tickets*.
   Use **Reserve (pay later)** instead if they have not paid; it runs out by itself
   (15 min standard, 30 min member).

**Who has a seat?** Hover over it, or click a red or amber seat: *Seat details* shows the
customer's name and the ticket is selected in the list.

| Try this | You should see |
| --- | --- |
| Sell C5, C6 to Rawa Ahmed, then pick Dana Karim and click C5 | "Sold to Rawa Ahmed" in Seat details |
| Sell 7 seats to Rawa Ahmed | Refused: standard customers may have at most 6 |
| **Walk-in** twice, sell 6 seats to each | Both allowed: each walk-in has their own limit |
| **Add patron** with the name `@@@` | Refused; the dialog stays open to fix it |
| **Add patron** "Sara Ali" as Member, sell her 8 seats | Sold (members may have 10); Seat details says "Sold to Sara Ali (card C1)" |
| Sold tickets: **Customer arrived**, then **Cancel ticket** | Cancel refused: already checked in |
| Erbil Drama School (a group), sell 10 seats | Refused: group booking is switched off |
| Tick **Group booking on**, try again on Hamlet / Macbeth | Allowed on Hamlet; refused on Macbeth (approval revoked) |
| Tick **Notices fail**, sell | Ticket kept, warning that the notice was not sent |
| Tick **Patron registry down**, sell | Refused: patron registry unavailable |

**Card numbers:** **P** = from the theater's patron registry (read-only to us),
**C** = added at our counter, **W** = walk-in. **H** = a reservation (hold), **B** = a sold ticket (booking).

**Why the card number (P100) is there:** two customers can have the same name, so the
system keys on the card number from the patron registry. The screen shows the name
first; the card number and ticket ref (H1, B2) are only for telling things apart.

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
| Composite | `FirstMatchPatronDirectory`: patrons added at the counter first, then the legacy registry |
| DIP / ISP | narrow ports in `domain.port`, constructor injection, one composition root |
| Feature flag | `group.booking.enabled`, default off, fails closed |

## Documents

**Start here (Sprint 0 → Sprint 1):**
1. [Requirements Gathering](docs/milestone-1/1-Requirements-Gathering.pdf) (Sprint 0, 20–27 Nov)
2. [Low-Fidelity Wireframes](docs/milestone-2/2-Low-Fidelity-Wireframes.pdf) (Sprint 1, 28 Nov – 3 Dec)
3. [Vertical Slice](docs/milestone-2/3-Vertical-Slice.pdf) (Sprint 1, 1–4 Dec)

| Milestone | Folder |
| --- | --- |
| 1 · Sprint 0: vision, domain model, backlog, wireframes, DoD | [docs/milestone-1](docs/milestone-1) |
| 2 · Sprint 1: smells and SOLID, ports and DIP, TDD and doubles, retro | [docs/milestone-2](docs/milestone-2) |
| 3 · Sprint 2: Adapter, Strategy and State, layers, retro | [docs/milestone-3](docs/milestone-3), [ADR-001](docs/ADR-001-layered-architecture.md) |
| 4 · Sprint 3: legacy code, flow metrics, CR-01 flag and CI/CD, retro | [docs/milestone-4](docs/milestone-4), [ADR-002](docs/ADR-002-injected-change-and-flag.md) |

Also: [CHANGELOG.md](CHANGELOG.md) (what changed and why, in plain words),
[docs/DECISIONS-2026-12-04.md](docs/DECISIONS-2026-12-04.md) (every decision made today),
[docs/AI-ASSISTANCE.md](docs/AI-ASSISTANCE.md), [docs/evidence](docs/evidence) (build logs),
[docs/archive](docs/archive) (the 27 Nov first drafts).

## Honest status

Done and checked locally: all code, 150 passing tests, the gate, the jar, the window.

Hours and board dates were not logged at the time; the capacity tables and flow metrics
use estimates reconstructed afterwards, and each table says so. We committed directly to
`main` behind the CI gate; GitHub pull request reviews start next (see the retrospectives).

CI: the first GitHub Actions run passed on 4 Dec 2026
([run 47342082529](https://github.com/AlanSalamm55/theater-management/actions/runs/47342082529)).
