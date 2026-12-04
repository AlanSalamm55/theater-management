# 3. Vertical Slice

**Theater Management System** · SE506 · Team: Alan Salam Mohammed, Amanj Shekhmohamed Khdhir<br>
**Sprint 1** · 1–4 December 2026

---

## 3.1 What a vertical slice is

One thin feature built **through every layer**, from the screen down to storage, so it
can be demonstrated and tested end to end. It is the opposite of building all the
storage first, then all the logic, then all the screens: after a slice, something
real works.

## 3.2 The slice we chose

> **"A customer arrives, the clerk picks the show and the customer, clicks seats and
> sells them."**

It covers US-02 (see free seats), US-03 (hold), US-04 (confirm) and the wireframe W1.
Chosen because every other feature (cancel, check-in, groups) needs a sale to exist first.

## 3.3 Through every layer

| Layer | Package | What the slice adds |
| --- | --- | --- |
| Screen | `theater.ui` | `BoxOfficeFrame`: show list, customer list, seat map, **Sell** button |
| Use case | `theater.application` | `BoxOfficeService.sell(show, seats, customer)` = hold + confirm |
| Rules | `theater.domain` | `SeatAvailability` (what is free), `SeatLimitPolicy` (6 or 10 seats), `Booking` |
| Ports | `theater.domain.port` | `HoldRepository`, `BookingRepository`, `PatronDirectory`, `NotificationSender` |
| Storage and outside systems | `theater.infrastructure` | In-memory repositories, patron registry adapter, notice sender |

What happens when the clerk presses **Sell**:

1. The window reads the chosen show, customer and picked seats, and calls `service.sell(...)`.
2. The service looks up the customer, checks every seat is free **now**, and asks the
   customer's policy whether the number of seats is allowed.
3. A hold is saved, then turned into a booking straight away, and a confirmation notice is sent.
4. The window redraws: the seats turn red, the ticket appears under *Sold tickets*.
5. If any check fails, nothing is saved and the window shows the reason.

The window holds **no rules**. Every rule lives in the domain, so it is tested without
opening a window.

## 3.4 Acceptance examples, automated

| Example | Test |
| --- | --- |
| AQ-01 nothing sold: every seat free | `AvailabilityQueryTest.aq01_withNoHoldsEverySeatIsFree` |
| AQ-02 a held seat is not free | `aq02_aSeatHeldBySomeoneElseIsNotFree` |
| AQ-03 free again at the exact second a hold ends | `aq03_aSeatIsFreeAgainAtTheExactInstantItsHoldEnds` |
| AQ-04 other seats and shows unaffected | `aq04_aHoldOnOneSeatOrPerformanceLeavesTheOthersFree` |
| AQ-05 unknown show is an error | `aq05_askingAboutAnUnknownPerformanceIsAnErrorNotAnEmptyList` |
| Sell holds and confirms in one step | `CounterQueriesTest.sellHoldsAndConfirmsInOneStep` |
| A refused sale stores nothing | `CounterQueriesTest.aRefusedSaleStoresNothing` |
| Seven seats for a standard customer is refused | `AddPatronTest.theTypeDecidesTheSeatLimit` |
| "Who has this seat?" names the buyer | `CounterQueriesTest.bookingOnNamesTheBuyerAndForgetsThemAfterCancel` |

## 3.5 Test-first, for real

The hold-expiry rule (AQ-03) was written as a failing test first. The first code treated
the end of a hold as included and the test failed; one comparison fixed it; then the
rule was moved into one class, `TimeWindow`. Build logs: `docs/evidence/tdd-01-red.log`,
`tdd-02-green.log`, `tdd-03-refactor.log`.

## 3.6 Definition of Done check

| DoD item | Status |
| --- | --- |
| Acceptance examples automated | Done |
| Each test seen failing when its rule is broken | Yes: AQ-03 (3.5) and the seat-limit overflow (Milestone 2, Episode 2) |
| `bash scripts/check.sh` passes (layer rules, build, all tests) | Done |
| CI green on GitHub | Done: run 47343051909 |
| Reviewed by the other team member | Walked through together before the demo; pull requests from Sprint 2 on |
| README says how to run it | Done |

## 3.7 Demo (two minutes)

1. `java -jar target/theater-management.jar`
2. Show: Hamlet. Customer: Rawa Ahmed. Click C5 and C6. **Sell to customer**: seats turn red.
3. Pick Dana Karim, click C5: *Seat details* says "Sold to Rawa Ahmed".
4. Click 7 free seats for Rawa: refused, standard customers may have at most 6.
5. **Walk-in**, no name, sell one seat: a new card W1, sold.

## 3.8 What the slice taught us

| Finding | Change |
| --- | --- |
| Hold-then-confirm was two clicks for a customer paying now | One-click **Sell**; Reserve kept for pay-later |
| The first screen showed ids (P100, H1, B2) everywhere | Names first; ids moved to a small "Ref" column |
| Customers not in the registry could not buy | **Add patron** and **Walk-in** with their own cards |
| Names like `@@@` were accepted | A name rule in the domain (`PatronName`) |

Full list with reasons: `docs/DECISIONS-2026-12-04.md`.

## 3.9 Next

Widen from this slice: cancellation and check-in (State pattern), patron types
(Strategy), the legacy patron registry (Adapter), then the group booking change (CR-01).
