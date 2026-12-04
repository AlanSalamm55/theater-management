# Work log: what exists, and how it got here

Everything produced for the SE506 project so far, in the order it was made. All of it
on 27 November 2026 unless stated otherwise.

## 1. The project sign-up sheet

A Google Sheet for the class: one row per project, a team of two per row, columns for
both names and a contact email, and a Status column that fills itself in (Open, 1 of
2, Full). Link editing is on, so anyone with the link can fill it in. The project
titles were never pasted in, so column B is still empty.

## 2. Finding out what the assignment actually is

Checked Dr. Polla's site (polla.dev/ood-agile-book) and the book repository. The
assessed brief is not published anywhere on either; Appendix E says plainly that
deadlines, formats and rubrics come from the module descriptor and the module
leader's brief, which live on Moodle.

What the book does fix: Chapter 4 is Week 3, calls the kickoff work Sprint 0, and
says what you must do is steps 1 to 8 of Section 4.10, which together produce the
Milestone 1 evidence. Step 1 is the vision, boundaries, assumptions and two decision
records with review triggers.

The four milestones, from the book's chapter and week map: M1 Week 3 (Sprint 0 and a
repository with CI), M2 Week 6 (MVP, TDD, SOLID, demo, retrospective), M3 Week 9
(patterns and layered architecture), M4 Week 12 (the injected requirement change,
integration tests, CI/CD). Final demonstration and submission in Weeks 15 and 16.

## 3. The Milestone 1 pack

A document holding the whole kickoff: what the module asks and which Appendix C
template governs each piece, the vision and boundary, seven numbered assumptions, two
decision records, the epics and ordered backlog, US-02 refined with five acceptance
examples, the iteration goal and capacity plan, the team agreement, the Definition of
Done, the CI evidence plan, the evidence map, and a 24-question log recording every
decision taken on the team's behalf so either of us can overrule it.

## 4. The repository

Created at `theater-management`: conventional Java layout, a gate script, a GitHub
Actions workflow, `.gitattributes` keeping shell scripts in LF, and the pack split
into nine documents under `docs/`.

## 5. The toolchain

Neither Java nor Maven was installed. JDK 17 (Temurin) came from winget. Maven is not
in the winget catalogue, so Maven 3.9.16 was downloaded from downloads.apache.org and
its SHA-512 checked against Apache's published sum before unpacking it to
`C:\Users\alans\tools`. `JAVA_HOME` and both `bin` folders are now on the user
environment, so a new terminal finds `java` and `mvn` without any prefix.

## 6. The system itself

Twenty-two Java files in package `theater`, covering US-01 to US-06: open a
performance with its seating plan, list the free seats, hold seats for a named patron
with a fifteen-minute expiry, confirm a hold into a booking, cancel a booking, take a
seat out of service.

The design decisions worth naming: a hold is its own object rather than a seat
status (ADR-001); everything is in memory (ADR-002); time comes from an injected
`java.time.Clock`; availability is calculated by its own read-only class; the
half-open time rule lives once, in `TimeWindow`; every collection handed out is an
unmodifiable snapshot.

## 7. The tests, and one real red, green, refactor cycle

Twelve JUnit 5 tests: the five US-02 acceptance examples, five on holding and
confirming, two on snapshot safety. A hand-written `MutableClock` controls time.

The cycle was done for real and its three build logs are kept in `docs/evidence/`:
the AC-2 test was written first, the first implementation of `isLiveAt` treated the
expiry instant as inclusive, `mvn verify` failed for that reason
(`tdd-01-red.log`), one comparison was changed and it passed (`tdd-02-green.log`),
and then `TimeWindow` was extracted because the same rule appeared in two classes,
with the tests still passing (`tdd-03-refactor.log`).

## 8. The Milestone 2 paperwork

`MVP-DEMO.md` (how to run it, what each line of output establishes, and what the MVP
does not do), `TDD-SEQUENCE.md`, `SOLID-RATIONALE.md`, `RETROSPECTIVE.md`,
`MILESTONE-2-CHECKLIST.md` with all eight items and their state, and
`AI-ASSISTANCE.md` following template C.13.

## 9. Two documents for answering questions

A class diagram document (the drawn class diagram, what each class is for, every
relationship and why it is composition or aggregation or association, a drawn
sequence of a sale, and the questions he is most likely to ask with the answers), and
a terminology document (every theater word with its meaning and its name in the code,
the four distinctions people get wrong, a translation table from the book's lending
example, and a sixty-second spoken explanation).

## What is still missing

| Gap | Why it matters | Owner |
| --- | --- | --- |
| No remote repository, so no hosted CI run has ever happened | Milestone 1 and 2 both want it, and a workflow file is not a run | Amanj |
| No peer review | Neither of us wrote the code, so neither has reviewed it | Both |
| Neither of us has read or changed the code | Nobody can defend code they have not read | Both |
| The module's rules on AI use are unknown | This work was drafted by an assistant and declared in `AI-ASSISTANCE.md` | Alan, ask Dr. Polla |
| The capacity hours are placeholders | Every other number in the pack is real | Both |
| Two policy questions are open | Cancellation cut-off, and whether one clerk's hold blocks another | Both |
