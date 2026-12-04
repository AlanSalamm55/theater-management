# 4. Wireframes and plan

The three views were sketched first as text. The Swing window `ui.BoxOfficeFrame`
follows them (run `java -jar target/theater-management.jar`).

## View A: seat map (US-02, US-03, US-06)

```
+---------------------------------------------------------------+
| Performance: [Hamlet 18 Dec 19:00   v]   Patron: [P100     ]  |
+---------------------------------------------------------------+
|  A  [1][2][3][4][5][6][7][8][9][10]                           |
|  B  [1][2][X][4] ...         green = free   amber = held      |
|  C  [1][2][3][4][5][6] ...   red = sold     grey = out        |
|                              blue = picked                    |
| [Hold picked seats]   [Take picked seat out of service]       |
+---------------------------------------------------------------+
```

## View B: holds (US-04)

```
+-------------------------- Holds -------------------------------+
| H1  P100  Hamlet  C5, C6   expires 12:15                       |
| H3  P200  Hamlet  D1..D4   expires 12:31                       |
|                                     [Confirm]   [Release]      |
+----------------------------------------------------------------+
```

## View C: bookings and activity (US-05, US-07, US-08)

```
+-------------------------- Bookings ----------------------------+
| ID | Patron | Show   | Seats  | Status                         |
| B2 | P100   | Hamlet | C5, C6 | CONFIRMED                      |
|                          [Check in] [Complete] [Cancel]        |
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
| Hours available this sprint | **[TEAM: fill]** | **[TEAM: fill]** | |
| Minus meetings and reviews (~10%) | | | |
| Minus reserve for surprises (15–20%) | | | |
| **Hours to plan with** | | | |
| Points planned (backlog items 1–6) | | | 14 |

**Buffer:** if the reserve is used up, US-05 moves to the next sprint first; it is the
only item no other item depends on.

> These hours must be your real availability. The marker rewards an honest plan, not a
> perfect one.
