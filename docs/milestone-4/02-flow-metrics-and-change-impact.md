# 2. Flow metrics and change impact

**Theater Management System** · SE506 · Team: Alan Salam Mohammed, Amanj Shekhmohamed Khdhir

## Measurement contract

| Metric | Starts | Stops | Unit |
| --- | --- | --- | --- |
| **Lead time** | Card created in Ready | Card in Done (merged, CI green) | days |
| **Cycle time** | Card moved to Building | Card in Done | days |
| **Throughput** | — | Cards reaching Done per week | cards/week |
| **WIP** | — | Cards in Building + Review at one moment | cards |
| **Work item age** | Card moved to Building | now (for unfinished cards) | days |

Source: the board's card history. A card that goes back from Review to Building keeps
its original start.

## Our numbers

*We did not record card moves on the board when they happened. The dates below were
reconstructed afterwards from the commit history, our chat and our calendars, so treat
them as estimates. Dates are in 2026; "<1 day" is counted as 0.5.*

| Card | Ready | Building | Done | Lead time (days) | Cycle time (days) |
| --- | --- | --- | --- | --- | --- |
| EN-01 build + CI | 27 Nov | 27 Nov | 28 Nov | 1 | 1 |
| US-01 open a performance | 27 Nov | 28 Nov | 29 Nov | 2 | 1 |
| US-02 see free seats | 27 Nov | 28 Nov | 30 Nov | 3 | 2 |
| US-03 hold seats | 27 Nov | 30 Nov | 2 Dec | 5 | 2 |
| US-04 confirm a hold | 27 Nov | 1 Dec | 3 Dec | 6 | 2 |
| US-05 cancel a booking | 27 Nov | 3 Dec | 4 Dec | 7 | 1 |
| Adapter: legacy registry | 2 Dec | 3 Dec | 4 Dec | 2 | 1 |
| Strategy: patron types | 2 Dec | 3 Dec | 4 Dec | 2 | 1 |
| Four-layer packages | 2 Dec | 3 Dec | 4 Dec | 2 | 1 |
| State: booking lifecycle | 2 Dec | 4 Dec | 4 Dec | 2 | 0.5 |
| Counter window (GUI) | 3 Dec | 4 Dec | 4 Dec | 1 | 0.5 |

| Metric | Value | What it means |
| --- | --- | --- |
| **Average lead time** | 33 / 11 = **3.0 days** | A card waited about two days in Ready before anyone started it |
| **Average cycle time** | 13 / 11 = **1.2 days** | Once started, cards finished quickly: they were small enough |
| **Throughput** | Sprint 1: **5 cards**; Sprint 2: **6 cards** | Steady, but Sprint 2's six all landed in the last two days |
| **WIP** | 1–2 in Sprint 1; **4** on 3–4 Dec | Over our limit of 2 in the last days: the batch problem below |
| **Work-item age** | 0 unfinished cards at the end of Sprint 2; CR-01 started 4 Dec, age 0 | Nothing was left half-done |

**What this tells us:** lead time is mostly *waiting*, not working (3.0 days lead vs 1.2
days cycle). US-04 and US-05 sat in Ready for most of the sprint. At the end we broke our
own WIP limit and merged six cards in two days, which is a large batch, the opposite of
flow. Starting the next card only after the previous one is Done would have spread the
work out.

## Why velocity would mislead here

1. **Velocity as a target.** Points are our own estimates. If velocity is used to judge
   the team, the easy way to "improve" is to estimate every card higher. Nothing gets
   delivered faster. It also cannot compare teams: our "3 points" is not another pair's.
2. **Commit counts as productivity.** Our 4 December looks busy in the log, but one
   commit (`a733021`) holds a whole restructure and others only fix a hash in a doc.
   Counting commits rewards splitting work into tiny commits, not finishing cards.

Lead time and throughput use calendar time and finished cards, which cannot be inflated
that way.

## Assumptions: held vs revised

| ID | Assumption (Sprint 0) | Now |
| --- | --- | --- |
| A2 | Every hold lasts 15 minutes | **Revised:** depends on category (15 min / 30 min / 1 day) |
| A3 | At most 6 seats per patron | **Revised:** 6 / 10 / one block of 40 |
| A5 | Half-open time windows | **Held** |
| A6 | No logins | **Held** |
| A7 | Everything in memory | **Held** |
| new | Patron typed as a name | **Revised:** looked up in the legacy registry |

## CR-01 change footprint

CR-01: *"Groups (schools, clubs) may book a block of up to 40 seats for one performance
if the outreach office has approved them. Off until the outreach office is ready."*

| Untouched | A few lines changed | New |
| --- | --- | --- |
| `TimeWindow`, `Seat`, `Performance`, `SeatHold`, `Booking` | `PatronCategory` (+`GROUP`) | `GroupPolicy` |
| `SeatLimitPolicy`, `SeatAvailability` | `BoxOfficeService.hold` (+3 lines: call the gate for GROUP) | `GroupBookingGate` |
| All repositories, the notice sender | `LegacyPatronRegistryAdapter` (+`G` tier) | `ApprovalRegister`, `GroupApproval`, `ApprovalRegisterException` |
| `BookingLifecycleTest`, `AvailabilityQueryTest` | `CompositionRoot` (+wiring) | `FeatureFlags`, `PropertiesFeatureFlags`, `CsvApprovalRegister` |
| | `BoxOfficeFrame` (+flag checkbox) | `FeatureDisabledException`, `ApprovalRequiredException` |
| | | `config/group-approvals.csv`, `GroupBookingTest`, `CsvApprovalRegisterTest` |

The footprint is mostly the *New* column. That is OCP and DIP paying off: the Strategy
map took a new policy, and the port pattern took a new boundary.
