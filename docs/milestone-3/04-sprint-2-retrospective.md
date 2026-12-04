# 4. Sprint 2 retrospective

**Theater Management System** · SE506 · Team: Alan Salam Mohammed, Amanj Shekhmohamed Khdhir

## Capacity: forecast vs actual

| | Forecast | Actual |
| --- | --- | --- |
| Cards | Adapter, Strategy, State, layers, GUI | All Done |
| Hours, Alan | 9 | 12 |
| Hours, Amanj | 7.5 | 7 |

*Hours were not logged on cards at the time; these are the team's estimates, reconstructed afterwards from the commit history and our calendars.*


## Review and Git workflow

We worked as a pair and committed directly to `main`; every commit had to pass the gate (`bash scripts/check.sh`: forbidden-import check, build, all tests), locally and in GitHub Actions. Review happened by the other person reading the change and running the window before the next card started. Pull requests on GitHub are the next step (see the action below).

## Retrospective (C.12)

| Went well | Did not go well | Try next |
| --- | --- | --- |
| The architecture rule is a test, so it cannot be forgotten | The GUI first showed lapsed holds; the fix (`liveHolds()`) had to go in the service, not the window | Ask "is this a rule?" before writing logic in a UI class |
| The translation table made the Adapter tests obvious | Swing code is hard to unit test | Keep the window thin; every rule stays in the service |

**One action, with an owner:** Amanj checks every new class in a review against the dependency matrix before it is merged.
