# 1. Vision and scope (Sprint 0)

**Theater Management System** · SE506 · Team: Alan Salam Mohammed, Amanj Shekhmohamed Khdhir

## Vision

A box office clerk can see which seats are free for a performance, hold them for a
named patron while the patron decides, and confirm the sale, **without the same seat
ever being sold twice**.

## Scope

| Baseline (Sprint 0 / MVP) | Next slice (Sprints 1–2) | Deferred |
| --- | --- | --- |
| Open a performance with its seating plan (US-01) | Patron categories with different limits (Strategy) | Payment, refunds, card handling |
| See free seats (US-02) | Booking lifecycle: check in, complete (State) | Online self-service for the public |
| Hold seats for a patron, with expiry (US-03) | Patron lookup through the legacy registry (Adapter) | Several venues or auditoriums |
| Confirm a hold into a booking (US-04) | Confirmation notice to the patron | Pricing tiers, seasons, discounts |
| Cancel before check-in (US-05) | Layered packages with domain-owned ports | Database (everything is in memory) |
| Take a seat out of service (US-06) | Swing window for the clerk | Printing tickets |

## Constraints vs assumptions

**Constraints** are fixed by someone else. We cannot change them.

| ID | Constraint | Source |
| --- | --- | --- |
| K1 | Java 17, Maven, JUnit 5 | Module brief |
| K2 | One command (`bash scripts/check.sh`) builds and tests everything; CI runs it | Module brief, Appendix C |
| K3 | Four milestones, all due Sun 6 Dec 2026 00:00 | Moodle |
| K4 | Team of two (Alan, Amanj); the brief says 3–4 | Sign-up sheet. Asked Dr. Polla; no answer yet |

**Assumptions** are our guesses. Each one has a test or a revisit trigger.

| ID | Assumption | If it is wrong |
| --- | --- | --- |
| A1 | One auditorium, seating plan fixed when the performance opens | Seats need a venue and the plan its own lifecycle |
| A2 | A standard hold lasts 15 minutes | Change one number in `SeatLimitPolicy.standard()` |
| A3 | A standard patron may hold at most 6 seats per performance | Same: the limit is a policy value, not code |
| A4 | Money is not modelled | Pricing enters the domain; booking stops being only about seats |
| A5 | Time windows are half-open, `[start, end)` | The rule lives once, in `TimeWindow`, so one class changes |
| A6 | The clerk is trusted: no logins | Every command needs an actor |
| A7 | Data lives in memory | Swap the repository adapters; the ports stay |

## Decision notes

**DN-1: A hold is its own object, not a seat status.**
A seat can be held for one performance and free for another, and a hold expires on its
own. Putting `HELD` on `Seat` would mean a background job flipping it back.
`SeatHold` has a `TimeWindow`; whether a seat is held is *calculated* at a given instant.
*Revisit if:* holds need to survive a restart, or several clerks need to see each
other's holds live (then holds become shared storage, not a calculation).

**DN-2: Everything in memory behind repository interfaces.**
A database would cost a sprint and teach nothing the brief asks for. The interfaces
(`PerformanceRepository`, `HoldRepository`, `BookingRepository`) live in the domain, so a
database adapter can be added without touching the rules.
*Revisit if:* the data must survive closing the window, or two counters share data.
