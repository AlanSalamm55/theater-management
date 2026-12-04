# 1. Legacy code: characterisation and a seam (Sprint 3)

**Theater Management System** · SE506 · Team: Alan Salam Mohammed, Amanj Shekhmohamed Khdhir

The legacy class is `application.LateCancellationFeeReport`, a report Finance runs every
morning and pastes into Excel. Three commits show the steps:

| Commit | Step |
| --- | --- |
| `7c93f7b` | Brought in **as found**. No tests. |
| `226db2a` | Added a **seam** and 9 **characterisation tests**. One production line changed. |
| `865a27b` | **Refactored** under the tests. No test changed. |

## Smells (as found)

| Smell | Line | Why it matters |
| --- | --- | --- |
| Hidden clock: `LocalDate.now()` in the loop | fee calculation | Cannot test "3 days before the show" |
| Long method: parse, rule, format and total in one loop | `run` | Cannot test the fee rule alone |
| Nested `if` per category, duplicated twice | fee bands | Adding a category means editing both copies |
| Magic numbers `7`, `2`, `0.10`, `0.05`, `0.50`, `0.25` | fee bands | Nobody knows which is the policy |
| `double` for money | everywhere | Rounding drifts (see C9) |
| String `+` in a loop; `%n` (OS line ending) after a `\n` header | output | Mixed line endings on Windows |
| Bad rows skipped silently | `continue` | Finance never learns a booking is missing |

## Suspected defect SD-01

Any category that is not STANDARD or MEMBER (today: GROUP) pays **50% at 2–6 days**,
while standard pays 10%. It looks like a copy-paste of the "under 2 days" branch.
**Kept, not fixed.** A characterisation test records what the code *does*, and changing
money that Finance reports is a product decision. Pinned by test `c6_..._SD01`.
Question for the product owner: *what should a group pay at 2–6 days?*

## The seam

The smallest change that lets a test choose the date:

```java
public String run(List<String[]> rows) {
    return run(rows, LocalDate.now());        // callers unchanged
}

String run(List<String[]> rows, LocalDate today) { ... }   // package-private seam
```

## Characterisation cases

`LateCancellationFeeReportCharacterisationTest`, today pinned to 5 Dec 2026, locale pinned
to `ROOT` (because `String.format` follows the machine locale: another smell).

| # | Input | Recorded output |
| --- | --- | --- |
| C1 | No rows | header + `TOTAL FEES: 0.00` |
| C2 | STANDARD 20.00, 7 days ahead | fee 0.00 |
| C3 | STANDARD 6 days / MEMBER 2 days | 2.00 / 1.00 (10% / 5%) |
| C4 | STANDARD 1 day / MEMBER same day | 10.00 / 5.00 (50% / 25%) |
| C5 | Show 3 days in the past | treated as under 2 days: 10.00 |
| C6 | GROUP 400.00, 3 days (**SD-01**) | 200.00 |
| C7 | A short row and a `null` row | both skipped, no error |
| C8 | Three rows | total 11.00 |
| C9 | Three MEMBER 0.10 at 3 days | each shows 0.01, total 0.02 (double rounding) |

## Refactoring steps (each run against the 9 tests)

1. Extract `feeRate(category, daysAhead)` from the loop.
2. Replace the nested `if`s with one `switch` on category; `default -> 0.50` marked SD-01.
3. Name the bands: `FREE_FROM_DAYS = 7`, `REDUCED_FROM_DAYS = 2`.
4. `StringBuilder` instead of `+` in the loop; header as a constant.

**Not done, on purpose:** `BigDecimal` for money and reporting bad rows. Both change the
output, so they need Finance's agreement first. They are the next backlog items.
