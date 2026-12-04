# Epics and ordered backlog

Epics: **EP-1 Performances and seating**, **EP-2 Selling seats**, **EP-3 Changes and exceptions**.

Nothing here is inherited. The lending repository is a model for layout, gate script
and workflow, not a starter being extended, so no row is already supported.

| ID | Story | Epic | Status |
| --- | --- | --- | --- |
| EN-01 | Repository, build, gate script and hosted CI that runs on every push | Enabler | Partly done: Maven build and gate run locally; hosted CI never run |
| US-01 | As a clerk, I load a performance and its seating plan so that I can work on a specific show | EP-1 | Implemented |
| US-02 | As a clerk, I see which seats are free for a performance so that I can advise a patron | EP-1 | Implemented, AC-1 to AC-5 passing |
| US-03 | As a clerk, I hold chosen seats for a named patron so that they can decide without losing them | EP-2 | Implemented |
| US-04 | As a clerk, I confirm a hold into a booking so that the patron has those seats | EP-2 | Implemented |
| US-05 | As a clerk, I cancel a booking before the performance so that the seats return to sale | EP-3 | Implemented, no cut-off rule yet |
| US-06 | As a manager, I take a seat out of service so that a damaged seat is never sold | EP-3 | Implemented |

## Why that order

EN-01 first: Milestone 1 wants hosted CI evidence, and a repository access problem
found in the last week cannot be fixed by working harder. US-01 and US-02 next:
every other story needs a performance to exist and a way to see the result, and
US-02 is the thinnest slice a reviewer can watch end to end. US-03 and US-04 depend
on US-02 being correct, because a hold is only meaningful against a trustworthy
answer about what is free. US-05 and US-06 are exception cases and only become
interesting once a booking exists.

## US-02, the selected slice

**Actor and value.** A box office clerk needs to tell a patron, at the counter,
which seats are free for tonight's performance.

**Scope.** One performance, identified by its own identifier. The answer lists free
seats by row and number. Out of scope: choosing seats, holding them, price.

**Rules and assumptions.** A seat is free when it is in service, has no confirmed
booking for that performance, and has no hold that is still live. A hold is live
over the half-open window from when it was taken to when it expires, so at the
instant of expiry the seat is free again (A2, A5). The query creates nothing and
removes nothing.

**Dependencies.** US-01.

**Estimate.** 3 points, relative to US-01 at 2.

### Acceptance examples

| ID | Given | When | Then | State afterwards |
| --- | --- | --- | --- | --- |
| AC-1 | A performance with 10 seats; A1 and A2 booked; A3 held and still live | The clerk asks for free seats | 7 seats are listed, and A1, A2 and A3 are not among them | Unchanged: 2 bookings, 1 hold |
| AC-2 | A hold on A3 whose expiry time is exactly now | The clerk asks for free seats | A3 is listed as free | Unchanged: the lapsed hold is not deleted by the query |
| AC-3 | Seat B7 is out of service; nothing is booked or held | The clerk asks for free seats | B7 is not listed, and the count excludes it | Unchanged |
| AC-4 | No performance exists with the identifier the clerk typed | The clerk asks for free seats | The clerk is told the performance is unknown; no list is produced | Unchanged: nothing is created |
| AC-5 | Any performance with at least one free seat | The clerk asks twice in a row | Both answers are identical | Unchanged after both calls |

**Completion evidence.** Five automated checks, one per example, each seen to fail
when the rule it guards is broken.
