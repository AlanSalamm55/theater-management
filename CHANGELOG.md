# Change log

**Theater Management System** · SE506 · Team: Alan Salam Mohammed, Amanj Shekhmohamed Khdhir

What changed, in plain words, newest first. Each entry says **what** and **why**.

## 4 Dec 2026 (later): walk-ins and name checks

- **Walk-in button (US-10).** One click, name optional, standard, own card W1, W2, ...
  Why: someone who just wants a ticket should not have to register, but must not share
  a seat limit with every other stranger.
- **Name rule** (`PatronName`): letters of any alphabet, digits after the first letter,
  spaces, `'`, `-`, `.`; 2–50 characters. Symbols and emoji are refused. If a name is
  refused, the dialog stays open with what was typed.
- **Decisions log:** `docs/DECISIONS-2026-12-04.md` lists every decision made today.
- 150 tests (each row of a table test counts as one).

## 4 Dec 2026 (later): Add patron with a type

- **New customer became Add patron.** The clerk types a name and chooses Standard,
  Member or Group; the dialog shows that type's privileges (seats, reservation time)
  before saving. Why: members and groups also need to be added, not only strangers.
- Privileges come from the type, not a number per person, so changing what "Member"
  means changes it for everyone in one place.
- A new Group still needs the group flag on and an outreach approval (CR-01).
- Counter cards are now **C1, C2, ...** (C for counter) instead of W.
- 7 tests replace the 5 walk-in tests (119 in total).

## 4 Dec 2026 (later): new customers

- **New customer button (US-09).** Someone who is not in the patron registry gets their
  own card number (W1, W2, ...) as a standard customer. Why: a shared "walk-in" account
  would make all strangers share one 6-seat limit.
- They are kept in our own list (`InMemoryWalkInPatrons`) because the legacy registry
  is read-only to us. `FirstMatchPatronDirectory` checks our list first, then the
  registry, so a walk-in can still buy while the registry is down.
- Step numbers removed from the screen labels (the "4." on Sell looked like a seat count).
- 5 new tests (117 in total).

## 4 Dec 2026 (later): easier counter screen

- **The window follows the clerk's steps:** 1. show, 2. customer, 3. seats, 4. Sell.
  Why: the old screen made you type a card number and do hold then confirm.
- **One-click Sell** (`BoxOfficeService.sell`) for customers paying now. Reserve is still
  there for pay-later.
- **Who has this seat?** Hover or click a taken seat to see the customer's name; the
  matching ticket is selected. New queries `bookingOn` and `liveHoldOn`.
- **Names instead of ids:** customers picked from a list by name; tickets and
  reservations show names, show titles and minutes left. Ids kept as a small "Ref".
- 5 new tests (112 in total).

## 4 Dec 2026: Sprints 1–3

**Code**
- **Split the code into four layers** (`ui`, `application`, `domain`, `infrastructure`).
  Why: the rules can be tested without Swing, files or a real clock, and new outside
  systems plug in without touching the rules.
- **Patron categories with their own limits** (Strategy). Standard: 6 seats, 15 min.
  Member: 10 seats, 30 min. Group: one block of up to 40, 1 day.
- **Booking lifecycle** (State): confirmed → checked in → completed, or confirmed →
  cancelled. Why: you cannot cancel after the patron is already inside.
- **Patrons come from the legacy registry** through an Adapter. Why: we cannot change
  the old system, and its one-letter codes should not leak into our code.
- **Confirmation notice** with an audit trail (Decorator). If the notice fails, the
  booking is kept and the clerk is told.
- **CR-01 group booking** behind the `group.booking.enabled` flag, off by default,
  approvals read from `config/group-approvals.csv`. A broken file refuses the sale.
- **Swing window** for the clerk: seat map, holds, bookings, activity log, and three
  switches to show the flag and the failure cases.
- **Bug fixed:** the seat limit check could overflow with huge numbers and say "yes".
  Found by a contract test that runs against every policy.
- **Legacy fee report** added as found, then given a date seam, 9 characterisation tests
  and a small refactor. A suspected defect (SD-01: groups charged 50%) is recorded,
  not fixed, until Finance decides.

**Tests and build**
- 12 tests → **107 tests**. Test doubles: stub clock, fake storage, spy and fault senders.
- The gate now checks forbidden imports first, then builds and tests.
- CI file renamed to `ci.yml`; it also keeps the runnable jar.
- `.gitattributes` keeps shell scripts in LF so the gate runs on Linux CI.

**Docs**
- New folders `docs/milestone-1` to `docs/milestone-4`, two ADRs, this change log.
- The 27 Nov drafts moved to `docs/archive`.

## 27 Nov 2026: Sprint 0 baseline

- One package `theater`, US-01 to US-06, 12 tests, gate script and CI workflow.
- First red-green-refactor cycle on the hold expiry instant (logs in `docs/evidence`).
