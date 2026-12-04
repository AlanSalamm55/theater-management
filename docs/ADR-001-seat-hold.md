# ADR-001: A seat hold is its own object, not a flag on the seat

Date: 27 November 2026
Status: Proposed, to be accepted at the kickoff meeting

## Context

A clerk holds seats while a patron decides, and the hold expires if nothing is
confirmed. A hold therefore has a patron, a time it was taken and a time it lapses.
The seat itself has none of that: it has a row, a number and whether it can be sold
at all.

## Decision

`SeatHold` is a separate object referring to a seat and a performance. A seat's own
state covers only AVAILABLE and OUT_OF_SERVICE. Whether a seat can be sold right now
is answered by asking the holds and the bookings, not by reading a field on the seat.

## Alternatives considered

- A `status` field on the seat, set to HELD and cleared on expiry: fewer objects, but
  the expiry time and the patron have nowhere to live, and clearing the field on time
  needs a sweep that silently rewrites domain state.
- A boolean `isHeld` with a separate map of expiries: the same thing, with the data
  split across two places that can disagree.

## Consequences

Easier: expiry becomes a question about time rather than a job that must run, and a
lapsed hold leaves a record we can show in a demonstration. Harder: every
availability answer consults two collections, so that query needs its own tests.
Unsolved: whether a lapsed hold is deleted or kept as history.

## Validation and review

Discussed between the two of us. No independent review has taken place.

## Revisit triggers

Holds need to survive a restart; or a patron may hold the same seat for two
performances and we find we are comparing holds across performances.
