# 3. TDD and test doubles

**Theater Management System** · SE506 · Team: Alan Salam Mohammed, Amanj Shekhmohamed Khdhir

## Episode 1: the expiry instant (Sprint 0, real logs)

- **Red.** Test first: at exactly 15 minutes the seat must be free. The first
  `isLiveAt` used `!moment.isAfter(expiresAt)` (inclusive end). The build failed for
  that reason: `evidence/tdd-01-red.log`.
- **Green.** One comparison changed to `moment.isBefore(expiresAt)`:
  `evidence/tdd-02-green.log`.
- **Refactor.** The same half-open rule was written in two classes, so it was extracted
  into `TimeWindow`. No test changed: `evidence/tdd-03-refactor.log`.

## Episode 2: integer overflow in the seat limit (Sprint 1, 4 Dec)

- **Red.** A contract test for *every* `PatronPolicy`: nonsense input must be a "no".
  `permits(Integer.MAX_VALUE, 1)` returned **true** for standard and member, because
  `held + asked` overflowed to a negative number: `evidence/tdd-04-overflow-red.log`.
- **Green.** Compare without adding: `asked <= max - held`:
  `evidence/tdd-05-overflow-green.log`.
- **Refactor.** Nothing else needed. The comment `// no overflow` says why the line
  looks unusual.

*Lesson:* the bug was found by testing the **contract** (LSP), not one example.

## Test table (Arrange, Act, Assert)

150 tests in total; a selection:

| # | Test | Arrange | Act | Assert |
| --- | --- | --- | --- | --- |
| 1 | `aq01_withNoHoldsEverySeatIsFree` | Hamlet, 50 seats | `freeSeats` | 50 |
| 2 | `aq03_aSeatIsFreeAgainAtTheExactInstantItsHoldEnds` | Hold C5 at 12:00 | ask at 12:14:59 and 12:15 | held, then free |
| 3 | `aRefusedHoldTakesNoSeatsAtAll` | C6 held | hold C5+C6 | refused; C5 still free |
| 4 | `theStandardLimitCountsHoldsAndBookingsTogether` | 3 booked + 3 held | hold 1 more | `PolicyViolationException` |
| 5 | `aHoldCannotBeConfirmedAtTheInstantItExpires` | hold, clock +15 min | `confirm` | `HoldNotLiveException`, no booking |
| 6 | `cancellingAfterCheckInIsRefusedAndTheSeatStaysSold` | booking, checked in | `cancel` | refused; seat SOLD |
| 7 | `confirmingSendsExactlyOneNoticeWithTheBookingInIt` | hold C5, C6 | `confirm` | spy has exactly one notice, exact text |
| 8 | `aRefusedConfirmationSendsNothing` | hold expired | `confirm` | refused; spy has 0 notices |
| 9 | `whenTheNoticeFailsTheBookingIsKeptAndTheResultSaysSo` | sender always throws | `confirm` | booking kept, 1 attempt, flag false |
| 10 | `aRegistryOutageIsAFailureNotAMissingPatron` | registry switched off | `hold` | `DirectoryException`; 50 free |
| 11 | `everyPolicyAnswersNoToNonsenseInsteadOfThrowing` | each policy | `permits(-1,1)`, `permits(MAX,1)` | false, no exception |
| 12 | `refusedTransitionsThrowAndLeaveTheStateUnchanged` (9 rows) | booking in state X | illegal action | exception; still X |

## Test doubles

| Double | Kind | Replaces | Why this kind |
| --- | --- | --- | --- |
| `MutableClock` | **Stub** | `Clock` | Returns a time we choose; tests the exact expiry instant |
| `InMemory*Repository` | **Fake** | storage | Real working behaviour, just not durable |
| `SpyNotificationSender` | **Spy** | `NotificationSender` | Records every notice: checks exact payload, **once**, and **zero** on refusal |
| `notice -> { throw new NotificationException(..) }` | **Fault double** | `NotificationSender` | Proves the booking survives a failed notice |
| `CountingApprovalRegister` | **Fake + counter** | `ApprovalRegister` | Proves the register is never opened while the flag is off |
| `SyntheticPatronRegistry` | **Fake** of the legacy system | `LegacyPatronRegistry` | Lets us test the *real* adapter, including an outage |

We used no mocking library. Each double is a few lines and reads like the rule it tests.
We do **not** mock `CsvApprovalRegister` in its own tests; see Milestone 4 §3.
