# Vision, boundary and assumptions

## Vision

A box office clerk can see which seats are free for a performance, hold them for a
named patron while the patron decides, and confirm the sale, without the same seat
ever being sold twice.

## Boundary

One venue, one auditorium, assigned seating, staff at a counter.

| In scope | Out of scope |
| --- | --- |
| Performances with a start and end time | Online self-service booking by the public |
| Seats with a row and number, and their state | Payment, card handling, refunds |
| Availability query for a performance | Printing or emailing tickets |
| Holding seats for a patron, with expiry | Several venues or auditoriums |
| Confirming a hold into a booking | Pricing tiers, discounts, seasons |
| Cancelling a booking before the performance | Seating plan editing in the running system |
| Taking a seat out of service | Reporting, dashboards, box office takings |

## Assumptions

| ID | Assumption | If it is wrong |
| --- | --- | --- |
| A1 | One auditorium, with a fixed seating plan loaded at startup | The plan becomes an entity with its own lifecycle, and seats need a venue |
| A2 | A hold expires 15 minutes after it is taken | The expiry rule moves into policy and needs its own tests |
| A3 | One patron may hold at most 6 seats per performance | The limit becomes configurable and the rule object grows a parameter |
| A4 | All seats cost the same, and money is not modelled at all | Pricing enters the domain and the booking stops being a pure seat question |
| A5 | A performance is a half-open window, start inclusive, end exclusive | Overlap arithmetic changes everywhere it is used |
| A6 | The clerk is trusted; there are no user accounts or permissions | Authentication arrives and every command needs an actor |
| A7 | Data lives in memory for Milestone 1, with no database | Persistence becomes a boundary object, which is Chapter 10 work, not now |
