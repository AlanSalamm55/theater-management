# Evidence map

The map is from Section 4.7 of the book. Keep the state column honest; an explicit
gap is worth more than an invented run.

| Evidence | Where it lives | State |
| --- | --- | --- |
| Vision and scope | `docs/VISION.md` | Drafted, not agreed between us yet |
| MVP flow and what it does not do | `docs/MVP-DEMO.md` | Runs; output recorded |
| Red, green, refactor sequence | `docs/TDD-SEQUENCE.md`, `docs/evidence/` | Three real runs kept |
| OO and SOLID rationale | `docs/SOLID-RATIONALE.md` | Written |
| Controlled clock | `src/test/java/theater/MutableClock.java` | Written and used by every time-dependent test |
| AI assistance record | `docs/AI-ASSISTANCE.md` | Written; module's AI rules still to confirm |
| Epics, stories, ordered backlog | `docs/BACKLOG.md` | Drafted |
| Wireframes and acceptance examples | `docs/BACKLOG.md`, `src/test/java` | Five examples automated and passing; no wireframe yet |
| Capacity and iteration plan | `docs/ITERATION-01.md` | Placeholder hours, needs real availability |
| Team agreement and review record | `docs/TEAM-AGREEMENT.md`, pull requests | Drafted; no review has happened |
| Repository and README | This repository | US-01 to US-06 implemented, 12 tests passing locally; no remote yet |
| Passing CI result | Actions run, linked by commit | Not yet run: no remote repository |
| Deliberate failure and restored pass | Two further runs on a practice branch | Not yet run |
| Decision and limitation notes | `docs/ADR-001-seat-hold.md`, `docs/ADR-002-in-memory-inventory.md` | Drafted, status proposed |

## The three CI runs to keep

1. A passing run on main, for a known commit.
2. A deliberate failure on a practice branch: break one assertion, push, keep the red
   run. A green badge alone never proves the gate can fail.
3. The restored pass after reverting it.

A workflow file is not a run. If the hosted service will not cooperate, keep the
local evidence and record the missing hosted run as a gap with a named owner.
