# ADR-002: CR-01 group booking behind a feature flag, failing closed

**Theater Management System** · SE506 · Team: Alan Salam Mohammed, Amanj Shekhmohamed Khdhir

**Status:** Accepted (Sprint 3). **Deciders:** Alan, Amanj.

## Context

CR-01 arrived mid-project: groups may book up to 40 seats for one performance if the
outreach office approved them. The outreach office keeps approvals in a spreadsheet
exported as CSV, and is not ready to start on a fixed date.

## Decision

1. A new `GroupPolicy` (Strategy) for the seat limit: one block, 1–40 seats, 1-day hold.
   Kept pure, so it still honours the `PatronPolicy` contract.
2. A separate `GroupBookingGate` in the application layer for the approval check, behind
   two ports: `FeatureFlags` and `ApprovalRegister`.
3. Flag `group.booking.enabled`, **default OFF**, checked before the register is read.
4. A missing, unreadable or malformed register **refuses** the sale (fail closed).

## Options considered

| Option | Why not |
| --- | --- |
| Put the approval check inside `GroupPolicy.permits` | Breaks LSP: a method that promised never to throw would read a file and throw |
| A long-lived feature branch until outreach is ready | Merge pain; the code would not be tested with everything else |
| Fail open (allow the sale if the file is broken) | 40 seats sold on a broken spreadsheet cannot be taken back easily |

## Consequences

- ✔ CR-01 is merged and tested while switched off; turning it on is a setting.
- ✔ Rollback is unticking the flag. Existing bookings stay.
- ✘ Two code paths (flag on and off) until the flag is retired. Journey tests cover both.
- ✘ A broken CSV blocks all group sales until fixed. The error message says why.

## Revisit if

Approvals move to a real system (replace `CsvApprovalRegister` with a new adapter; the
port stays), or groups have run a full season (retire the flag, see Milestone 4 §3).
