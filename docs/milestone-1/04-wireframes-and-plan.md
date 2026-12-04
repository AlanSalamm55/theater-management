# 4. Wireframes and plan

**Theater Management System** · SE506 · Team: Alan Salam Mohammed, Amanj Shekhmohamed Khdhir

The three views were sketched first as text, then revised after trying the first
window (it showed ids instead of names, and selling took two steps). The Swing window
`ui.BoxOfficeFrame` follows them (run `java -jar target/theater-management.jar`).

## View A: seat map (US-02, US-03, US-06)

```
+---------------------------------------------------------------+
| 1. Show: [Hamlet - Fri 18 Dec, 19:00 v]                        |
| 2. Customer: [Rawa Ahmed - STANDARD - card P100 v]  ok        |
+---------------------------------------------------------------+
|  A  [1][2][3][4][5][6][7][8][9][10]                           |
|  B  [1][2][X][4] ...         green = free   amber = held      |
|  C  [1][2][3][4][5][6] ...   red = sold     grey = out        |
|                              blue = picked                    |
| Picked: C5, C6 (2)          Free: 58 of 60                    |
| [4. Sell to customer] [Reserve (pay later)] [Mark broken]     |
| Hover / click a red seat -> "Sold to Rawa Ahmed, Paid"        |
+---------------------------------------------------------------+
```

## View B: reservations, not paid (US-03, US-04)

```
+-------------------------- Holds -------------------------------+
| Rawa Ahmed  Hamlet  C5, C6   12 min left                       |
| Dana Karim  Hamlet  D1..D4   28 min left                       |
|                       [Customer paid: sell]  [Release seats]   |
+----------------------------------------------------------------+
```

## View C: sold tickets and activity (US-05, US-07, US-08)

```
+-------------------------- Bookings ----------------------------+
| Customer   | Show   | Seats  | Status  | Ref                   |
| Rawa Ahmed | Hamlet | C5, C6 | Paid    | B2                    |
|        [Customer arrived] [Show over] [Cancel ticket]          |
+----------------------------------------------------------------+
| [ ] Group booking flag  [ ] Notices fail  [ ] Registry down    |
| 12:00:01 Held [C5, C6] as H1 ...                               |
| 12:00:09 Refused: Cannot cancel a CHECKED_IN booking           |
+----------------------------------------------------------------+
```

A refusal is always shown as a message with the reason; nothing fails silently.

## Capacity plan (C.6)

| | Alan | Amanj | Total |
| --- | --- | --- | --- |
| Hours available this sprint | 12 | 10 | 22 |
| Minus meetings and reviews (~10%) | 1.2 | 1 | 2.2 |
| Minus reserve for surprises (15–20%, we used 15%) | 1.8 | 1.5 | 3.3 |
| **Hours to plan with** | **9** | **7.5** | **16.5** |
| Points planned (backlog items 1–6) | | | 14 |

| Task (vertical slice US-02 → sell) | Owner | Hours |
| --- | --- | --- |
| Refine contract and acceptance examples AQ-01..05 | Amanj | 2 |
| OO model and implementation of the slice | Alan | 6 |
| AAA test specification and tests | Amanj | 3.5 |
| Peer review and walkthrough rehearsal | both | 2 |
| **Allocated** | | **13.5** |
| **Unallocated uncertainty buffer** | | **3** |

**Buffer:** if the reserve is used up, US-05 moves to the next sprint first; it is the
only item no other item depends on.

*Hours were not logged on cards at the time; these are the team's estimates, reconstructed afterwards from the commit history and our calendars.*
