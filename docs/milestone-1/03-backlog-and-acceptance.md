# 3. Backlog and acceptance

**Theater Management System** · SE506 · Team: Alan Salam Mohammed, Amanj Shekhmohamed Khdhir

## Epics and ordered backlog

| # | ID | Story | Epic | Est. |
| --- | --- | --- | --- | --- |
| 1 | EN-01 | Repository, gate script and CI that runs on every push | Enabler | 2 |
| 2 | US-01 | As a clerk, I open a performance with its seating plan so I can work on a show | EP-1 Shows and seats | 2 |
| 3 | US-02 | As a clerk, I see which seats are free so I can advise a patron | EP-1 Shows and seats | 3 |
| 4 | US-03 | As a clerk, I hold seats for a named patron so they can decide without losing them | EP-2 Selling | 3 |
| 5 | US-04 | As a clerk, I confirm a hold into a booking so the patron has those seats | EP-2 Selling | 2 |
| 6 | US-05 | As a clerk, I cancel a booking before check-in so the seats go back on sale | EP-3 Changes | 2 |

Later: US-06 seat out of service, US-07 check in, US-08 complete, CR-01 group booking,
US-09 add a patron at the counter with a type, US-10 sell to a walk-in without
registering (both added after trying the window).

**Why this order.** EN-01 first, because a broken pipeline found in the last week cannot
be fixed by working harder. US-01 and US-02 next: everything needs a performance, and
US-02 is the thinnest slice a reviewer can watch end to end. US-03 and US-04 need a
trustworthy answer about what is free. US-05 only matters once a booking exists.

## INVEST check (US-02)

| Letter | Check |
| --- | --- |
| Independent | Needs only US-01 |
| Negotiable | Lists free seats; how they are shown (list or seat map) is open |
| Valuable | The clerk can answer the patron's first question |
| Estimable | 3 points, compared with US-01 at 2 |
| Small | One query, one class (`SeatAvailability`) |
| Testable | AQ-01 to AQ-05 below |

## Story card (C.2)

| Field | US-02 See free seats |
| --- | --- |
| Actor | Box office clerk |
| Value | Tell the patron at the counter what is free tonight |
| Rule | Free = in service, not in an active booking, not in a live hold |
| Out of scope | Choosing, holding, price |
| Depends on | US-01 |
| Done when | AQ-01..05 automated and passing in the gate |

## Acceptance examples

| ID | Given | When | Then | State afterwards |
| --- | --- | --- | --- | --- |
| AQ-01 *empty* | Hamlet with 50 seats, nothing held or sold | Clerk asks for free seats | 50 seats listed | Unchanged |
| AQ-02 *overlap* | Rawa holds C5 | Clerk asks | C5 not listed, 49 listed, C5 shown HELD | Unchanged: 1 hold |
| AQ-03 *adjacent boundary* | Rawa's hold on C5 ends at 12:15 | Clerk asks at 12:14:59, then at 12:15:00 | Not free, then free; Dana can now hold it | Lapsed hold not deleted by the query |
| AQ-04 *different resource* | Rawa holds C5 at Hamlet | Clerk asks about C6 at Hamlet, and C5 at Macbeth | Both free | Unchanged |
| AQ-05 *equal / reversed / unknown* | A window with end = start or end before start; a performance id that does not exist | Create the window; ask for free seats | Both rejected with an error; no empty list | Nothing created |

Tests: `AvailabilityQueryTest.aq01..aq05`, `TimeWindowTest.equalOrReversedEndsAreRejected`.
