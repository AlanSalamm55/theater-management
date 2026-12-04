# 4. Sprint 2 retrospective

**Theater Management System** · SE506 · Team: Alan Salam Mohammed, Amanj Shekhmohamed Khdhir

## Capacity: forecast vs actual

| | Forecast | Actual |
| --- | --- | --- |
| Cards | Adapter, Strategy, State, layers, GUI | **[TEAM: fill]** |
| Hours, Alan | **[TEAM]** | **[TEAM]** |
| Hours, Amanj | **[TEAM]** | **[TEAM]** |

## Pull request reviews

| PR | Author | Reviewer | Comment | What changed |
| --- | --- | --- | --- | --- |
| **[TEAM: one real review of the Adapter or the State change]** | | | | |

## Retrospective (C.12)

> Draft points from the work. Confirm them in your real retro.

| Went well | Did not go well | Try next |
| --- | --- | --- |
| The architecture rule is a test, so it cannot be forgotten | The GUI first showed lapsed holds; the fix (`liveHolds()`) had to go in the service, not the window | Ask "is this a rule?" before writing logic in a UI class |
| The translation table made the Adapter tests obvious | Swing code is hard to unit test | Keep the window thin; every rule stays in the service |

**One action, with an owner:** **[TEAM]**.
