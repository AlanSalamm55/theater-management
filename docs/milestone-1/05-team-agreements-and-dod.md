# 5. Team agreements and Definition of Done

**Theater Management System** · SE506 · Team: Alan Salam Mohammed, Amanj Shekhmohamed Khdhir

Team: **Alan Salam Mohammed** and **Amanj Shekhmohamed Khdhir**.

## Definition of Done (C.4)

A card is Done when:

- [ ] Every acceptance example is an automated test, and each test has been seen to fail when its rule is broken
- [ ] `bash scripts/check.sh` passes (forbidden imports, build, all tests)
- [ ] CI is green for the merge commit
- [ ] The other person reviewed the pull request and the comments are resolved
- [ ] A design choice the card forced has a decision note or ADR
- [ ] The README still tells the truth about how to run it
- [ ] No commented-out code; no TODO without a backlog ID

**Acceptance criteria vs DoD.** Acceptance criteria say what *one story* must do. The DoD
is the same quality bar for *every* story. A story can pass all its criteria and still
not be Done, for example if it never ran in CI.

## Kanban board and WIP limit (C.7)

| Ready | Building | Review | Done |
| --- | --- | --- | --- |
| has acceptance examples | WIP ≤ 1 per person | WIP ≤ 2 total | DoD met |

Building + Review together ≤ 2. With two people this means: nobody starts a new card
while a review is waiting. A blocked card stays in its column, marked blocked, and
still counts.

## Branches and pull request review (C.8)

One short branch per card (`us-02-free-seats`). Nothing reaches `main` without a pull
request. The other person reviews within one working day.

A review checks three things: **the claim** (what the PR says it does), **the change**
(is it the smallest that works, does it follow the layer rules), **the evidence**
(does a test fail if the rule is broken, did CI pass).

Review record template:

| PR | Author | Reviewer | Comment | What changed in response |
| --- | --- | --- | --- | --- |
| *(used from Sprint 2 on, see the retrospectives)* | | | | |

We worked as a pair and committed directly to `main`; every commit had to pass the gate (`bash scripts/check.sh`: forbidden-import check, build, all tests), locally and in GitHub Actions. Review happened by the other person reading the change and running the window before the next card started. Pull requests on GitHub are the next step.

## Honesty rules

- A review, meeting or CI run that did not happen is never recorded.
- A wireframe is never presented as working code.
- A red CI job is fixed, never silenced.
