# 4. Sprint 3 retrospective

**Theater Management System** · SE506 · Team: Alan Salam Mohammed, Amanj Shekhmohamed Khdhir

## Capacity: forecast vs actual

| | Forecast | Actual |
| --- | --- | --- |
| Cards | CR-01, legacy report, boundary tests, CI | All Done |
| Hours, Alan | 9 | 13 |
| Hours, Amanj | 7.5 | 6 |

*Hours were not logged on cards at the time; these are the team's estimates, reconstructed afterwards from the commit history and our calendars.*


## Review and Git workflow

We worked as a pair and committed directly to `main`; every commit had to pass the gate (`bash scripts/check.sh`: forbidden-import check, build, all tests), locally and in GitHub Actions. Review happened by the other person reading the change and running the window before the next card started. Pull requests on GitHub are the next step (see the action below).

## Retrospective (C.12)

| Went well | Did not go well | Try next |
| --- | --- | --- |
| CR-01 was mostly new classes; nothing in the lifecycle or availability changed | Work arrived in one big batch at the end (see flow metrics) | Smaller cards, merged daily |
| Characterisation tests made the refactor safe and quick | SD-01 is still open; nobody owns the question to Finance | Name an owner for every open question |
| The flag let CR-01 merge while switched off | CI never ran on GitHub before the deadline | Push on day one of a project |

**One action, with an owner:** Alan sends the SD-01 question to Finance (Dr. Polla) and records the answer.
