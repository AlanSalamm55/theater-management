# ADR-002: Keep the seat inventory in memory for the kickoff baseline

Date: 27 November 2026
Status: Proposed, to be accepted at the kickoff meeting

## Context

The kickoff must produce a baseline that runs from a fresh checkout with one command.
No selected outcome in the first iteration needs data to survive a restart, and a
database would add setup that the marker cannot reproduce quickly.

## Decision

The seating plan is read from a file at startup; performances, holds and bookings
live in memory for the session. A restart loses every hold and booking.

## Alternatives considered

- An embedded database: survives restart, but it puts a storage boundary in front of
  the rules we are being assessed on, and it is Chapter 10 work.
- Writing bookings to a file as we go: half a persistence layer, with none of the
  guarantees and all of the failure cases.

## Consequences

Easier: the demonstration runs anywhere, and the tests stay fast and free of
fixtures. Harder: nothing can be demonstrated across two runs, so the scripted
journey must do everything in one session. Unsolved: how a later persistence story
will be introduced without rewriting the coordinator.

## Validation and review

Not yet reviewed. We will check it against the Milestone 1 demonstration script
before accepting it.

## Revisit triggers

A selected story needs a booking to survive a restart; or two people need to use the
same data at once.
