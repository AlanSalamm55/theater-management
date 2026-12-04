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

> **[TEAM: fill from your real board.]** We did not keep a board with dates, so we will
> not invent numbers. What we can measure honestly is the commit history:

| Card | First commit | Merged | Cycle time |
| --- | --- | --- | --- |
| Sprint 0 baseline | 27 Nov | 27 Nov | < 1 day |
| Layered restructure + patterns + GUI | 4 Dec | 4 Dec | < 1 day, but too big for one card |
| Legacy report (3 commits) | 4 Dec | 4 Dec | < 1 day |

**What this tells us:** a week with no merged cards (28 Nov–3 Dec), then everything at
once. That is a large batch, the opposite of flow. WIP was effectively 1 the whole time.

## Why velocity would mislead here

Velocity (points per sprint) would look excellent for the last sprint and zero for the
one before. It measures our estimates, not delivery, and it rewards inflating points.
It also cannot compare teams: our "3 points" is not another pair's "3 points". Lead time
and throughput use calendar time and finished cards, which cannot be inflated.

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
