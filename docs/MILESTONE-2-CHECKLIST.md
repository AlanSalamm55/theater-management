# Milestone 2 checklist

The eight items Chapter 7 puts at the front of the chapter, with the honest state of
each. A tick means the evidence exists and can be opened.

| # | Item | State | Evidence |
| --- | --- | --- | --- |
| 1 | A working MVP flow someone else can run from written instructions | Done | `MVP-DEMO.md` |
| 2 | Acceptance examples mapped to named tests | Done | `BACKLOG.md` AC-1 to AC-5, `FreeSeatsTest` |
| 3 | One red, green, refactor sequence from our own code | Done | `TDD-SEQUENCE.md`, three logs in `evidence/` |
| 4 | A short rationale for the OO and SOLID choices | Done | `SOLID-RATIONALE.md` |
| 5 | A justified test double or controlled clock | Done | `MutableClock`, justified in `SOLID-RATIONALE.md` |
| 6 | A build result for the revision demonstrated | Local only | `evidence/tdd-03-refactor.log`; no hosted run yet |
| 7 | Real review feedback and a retrospective with a next action | Gap and done | `RETROSPECTIVE.md`; no review has happened |
| 8 | A statement of what the MVP does not do | Done | end of `MVP-DEMO.md` |

## The two gaps, with owners

**Hosted CI (item 6).** Owner: Amanj. The workflow is written and has never run,
because there is no remote repository. A workflow file is not a run, so this stays a
gap until an Actions run exists for a known commit, plus the deliberate failure and
the restored pass.

**Peer review (item 7).** Owner: both. Neither of us has reviewed the other's work,
because neither of us wrote it: see `AI-ASSISTANCE.md`. The next action in the
retrospective fixes this.

Nothing in this list is a rubric. The approved Milestone 2 instructions decide what is
submitted.
