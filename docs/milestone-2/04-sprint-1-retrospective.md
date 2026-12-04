# 4. Sprint 1 retrospective

**Theater Management System** · SE506 · Team: Alan Salam Mohammed, Amanj Shekhmohamed Khdhir

## Capacity: forecast vs actual

| | Forecast | Actual |
| --- | --- | --- |
| Points | 14 | 14 (all six backlog items Done) |
| Hours, Alan | 9 | 11 |
| Hours, Amanj | 7.5 | 8 |
| Reserve used | 3.3 h | 2.5 h (the overflow bug in the seat limit) |

*Hours were not logged on cards at the time; these are the team's estimates, reconstructed afterwards from the commit history and our calendars.*

**Sprint 2 forecast:** Adapter for the legacy registry, Strategy for patron types, State
for the booking lifecycle, four-layer packages, the counter window. Same capacity
(~16 h net); the two-hour overrun says keep a 3 h buffer again.

## Review and Git workflow

We worked as a pair and committed directly to `main`; every commit had to pass the gate (`bash scripts/check.sh`: forbidden-import check, build, all tests), locally and in GitHub Actions. Review happened by the other person reading the change and running the window before the next card started. Pull requests on GitHub are the next step (see the action below).

| Change | What the reviewer checks |
| --- | --- |
| Layered restructure (`a733021`) | Does any domain class import infrastructure? Is `BoxOfficeService` only coordinating? |
| Fee report seam + refactor (`226db2a`, `865a27b`) | Did the refactor change any output? Is SD-01 recorded, not fixed? |

## Retrospective (C.12)

| Went well | Did not go well | Try next |
| --- | --- | --- |
| Contract test for every policy found a real overflow bug | Docs and code drifted apart; the old docs described a package that no longer exists | Update the doc in the same PR as the code |
| Narrow ports made every test double a few lines | Hours were never tracked, so the capacity table is guesswork | Log hours on each card when it moves to Done |
| Failure policy for notices decided *before* coding | Most work landed in one big commit instead of one PR per card | One branch and PR per card from now on |

**One action, with an owner:** Alan opens a pull request for each card and Amanj
reviews it within a day.
