# 3. Boundary tests, the feature flag and CI/CD

**Theater Management System** · SE506 · Team: Alan Salam Mohammed, Amanj Shekhmohamed Khdhir

## The boundary: the approval register file

`config/group-approvals.csv`, edited by the outreach office:

```
# patronId,performanceId,validUntil(yyyy-MM-dd),APPROVED|REVOKED
P300,HAMLET-1218,2026-12-31,APPROVED
P300,MACBETH-1219,2026-12-31,REVOKED
```

## Boundary contract tests

`CsvApprovalRegisterTest` uses a **real file** in a JUnit temp folder.

| # | Case | Expected |
| --- | --- | --- |
| 1 | Valid line | Approval read, live up to and including its date |
| 2 | Expired date | Read, but `isLiveOn(today)` is false |
| 3 | `REVOKED` | Read, but not live |
| 4 | Comments, blank lines, other pairs | Ignored; empty answer for our pair |
| 5 | Two lines for one pair | The last one wins |
| 6 | File missing | `ApprovalRegisterException` (never "no approval") |
| 7 | Wrong number of fields | Whole file rejected |
| 8 | Bad date (`31/12/2026`) | Whole file rejected |
| 9 | Unknown status (`MAYBE`) | Whole file rejected |
| 10 | A directory where the file should be (stands in for "share not reachable") | `ApprovalRegisterException` |
| 11 | File edited while running | Next lookup sees the change; no restart |

**Why not mock the boundary?** A mock of `CsvApprovalRegister` returns what *we think* the
file says. The bugs live exactly there: a date format, a stray comma, a missing file. A
real file is fast (milliseconds) and tests our reading of the format. *Inside* the
service tests we do use a fake register, because there we test the *service*, not the file.

## The feature flag

`group.booking.enabled`, **default OFF** (`PropertiesFeatureFlags.allOff()`). Checked
first in `GroupBookingGate`: with the flag off the file is **never opened**
(proved by `CountingApprovalRegister.lookups() == 0`). In the window: the
"Group booking flag" checkbox.

**Fail closed.** If the register is missing or corrupted, a group sale is refused with
`ApprovalRequiredException`. A half-trusted file must not approve 40 seats.

## End-to-end journeys

`GroupBookingTest`, through the real service with P300 (Erbil Drama School):

| # | Journey | Result |
| --- | --- | --- |
| 1 | **Flag OFF** | Group refused (`FeatureDisabledException`), register not opened; standard and member sales unchanged |
| 2 | **Flag ON + valid approval** | 20-seat block held for 1 day, then confirmed |
| 3 | **Flag ON + missing / expired / revoked / over 40 seats** | Refused; valid on its last day; the 40-seat limit is checked before the file is read |
| 4 | **Flag ON + corrupted register** | Refused (fail closed); no seats taken |

Also: `rollback_turningTheFlagOffAgainStopsNewGroupHolds`.

## Rollback and flag retirement

- **Rollback:** untick the flag (or set it false). New group holds stop at once;
  existing group holds and bookings are kept and run out normally. No deploy needed.
- **Retire the flag** when groups have run for one full season with no rollback:
  delete the flag check in `GroupBookingGate`, delete the `FeatureDisabledException`
  path and journey 1's group case, keep the approval check. One small PR.
- **Retire the feature** instead: remove `GROUP` from the policy map; the service then
  refuses to start, which shows every place still using it.

## Pipeline: five stages

| # | Stage | Where | Fails on |
| --- | --- | --- | --- |
| 1 | Checkout + JDK 17 | `.github/workflows/ci.yml` | — |
| 2 | Layer rules | `scripts/check.sh` step 1 | a forbidden import |
| 3 | Build + 150 tests | `mvn verify` | a compile error or a red test |
| 4 | Package | `mvn verify` builds `target/theater-management.jar` | — |
| 5 | Keep artifacts | upload test reports + jar | — |

**First hosted run:** green on 4 Dec 2026:
https://github.com/AlanSalamm55/theater-management/actions/runs/47342082529
(it ran on commit `3634c96`; commit messages were reworded afterwards, so the same code is
now `e321be6`. The run on the reworded history was also green:
https://github.com/AlanSalamm55/theater-management/actions/runs/47343051909)
(GitHub warned that the v4 actions run on a deprecated Node version; moving to the v5
actions is a small follow-up.)

## CI vs continuous delivery vs continuous deployment

| | What happens on every merge | Us |
| --- | --- | --- |
| **Continuous integration** | Build and test automatically; a red build is fixed first | ✔ `ci.yml` |
| **Continuous delivery** | The result is always releasable; a person presses "release" | Partly: the jar is built and kept, release is manual |
| **Continuous deployment** | Every green build goes live with no person involved | ✘ Not for a box office: a bad release sells seats twice. The feature flag is how we ship code dark instead. |
