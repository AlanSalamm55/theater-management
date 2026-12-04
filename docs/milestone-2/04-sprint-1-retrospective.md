# 4. Sprint 1 retrospective

**Theater Management System** · SE506 · Team: Alan Salam Mohammed, Amanj Shekhmohamed Khdhir

## Capacity: forecast vs actual

| | Forecast | Actual |
| --- | --- | --- |
| Points | 14 | **[TEAM: fill]** |
| Hours, Alan | **[TEAM]** | **[TEAM]** |
| Hours, Amanj | **[TEAM]** | **[TEAM]** |
| Reserve used | 15–20% | **[TEAM]** |

## Pull request reviews

Two real reviews are needed here. Do not invent them. Suggested PRs to review:

| PR | Author | Reviewer | What to look at | Comment | What changed |
| --- | --- | --- | --- | --- | --- |
| 1. Layered restructure (`a733021`) | Alan | Amanj | Does any domain class import infrastructure? Is `BoxOfficeService` only coordinating? | **[TEAM]** | **[TEAM]** |
| 2. Fee report seam + refactor (`226db2a`, `865a27b`) | Amanj | Alan | Did the refactor change any output? Is SD-01 recorded, not fixed? | **[TEAM]** | **[TEAM]** |

## Retrospective (C.12)

> Draft points taken from the commit history. Hold the real 15-minute retro together,
> then keep, change or delete each line.

| Went well | Did not go well | Try next |
| --- | --- | --- |
| Contract test for every policy found a real overflow bug | Docs and code drifted apart; the old docs described a package that no longer exists | Update the doc in the same PR as the code |
| Narrow ports made every test double a few lines | Hours were never tracked, so the capacity table is guesswork | Log hours on each card when it moves to Done |
| Failure policy for notices decided *before* coding | Most work landed in one big commit instead of one PR per card | One branch and PR per card from now on |

**One action, with an owner:** **[TEAM: name]** opens one PR per card in Sprint 2 and
the other reviews it within a day.
