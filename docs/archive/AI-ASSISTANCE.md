# AI assistance record: the Milestone 1 and 2 baseline

Written against the eight headings of template C.13.

## Task

Produce the Sprint 0 artefacts and a first MVP for the theater management system:
vision and scope, backlog, two decision records, the domain code for US-01 to US-06,
tests for the US-02 acceptance examples, and the build and workflow around them. The
team owns the requirements and every decision recorded here; the assistant was asked
to draft, not to decide.

## Tool and model

Claude (Claude Code, Opus 5), 27 November 2026, run from the project folder with
access to the course book's repository on this machine.

## Context given

The course book's manuscript (Chapter 3, Chapter 4, Chapter 7, Chapter 10 and
Appendices C, D and E), the module's chapter and week map, and the team's own facts:
two members, the theater domain, no existing code. No personal data beyond the two
team names, and no module credentials.

## Output received

1. The domain under `src/main/java/theater`, the tests under `src/test/java/theater`,
   the Maven build, the gate script, the workflow and every file in `docs/`:
   **accepted, pending the team's review**.
2. A first implementation of `SeatHold.isLiveAt` with an inclusive end instant:
   **rejected**, by the AC-2 test, which failed against it. See `TDD-SEQUENCE.md`.

## Decision

Accepted as a baseline to review, change and defend, not as a finished hand-in. Every
policy question the assistant could not settle was left open rather than invented:
they are in `OPEN-QUESTIONS.md` with owners.

## Changes made

None by hand yet. This is the point of exposure in the current state of the project:
neither team member has read, changed or reviewed the code, and until that happens
nobody can answer questions on it in a demonstration.

## Verification

Three Maven runs on this machine, 27 November 2026, logs in `docs/evidence/`:
`tdd-01-red.log` (12 tests, 1 failure, the intended one), `tdd-02-green.log` (12
tests, 0 failures), `tdd-03-refactor.log` (12 tests, 0 failures after the TimeWindow
extraction). The demonstration was run before and after the refactor and printed the
same output. The tests are independent of the assistant only in the weak sense that
they fail when the rules are broken, which was demonstrated for the expiry rule; they
were written by the same assistant that wrote the code.

## Limits

No hosted CI run has happened: there is no remote repository yet. No peer review has
happened. No test was written by a person. The tests cover the rules we thought of,
and the five US-02 examples specifically; they say nothing about concurrency,
persistence or anything outside the boundary in `VISION.md`.

**One thing to settle before submitting.** This record documents assistance on
assessed work. The module's own rules on AI use decide how much of this is permitted
and how it must be declared. Ask Dr. Polla, and keep his answer with this file.
