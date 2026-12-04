# 1. Requirements Gathering

**Theater Management System** · SE506 · Team: Alan Salam Mohammed, Amanj Shekhmohamed Khdhir<br>
**Sprint 0** · 20–27 November 2026

---

## 1.1 Goal of this sprint

Find out **what the box office needs** before writing any feature code. Sprint 0 ends
with a vision, a clear boundary, a first backlog, one story refined until it can be
tested, and a team agreement on how we work.

## 1.2 Where the requirements came from

| Source | What we took from it |
| --- | --- |
| Module brief and Moodle milestone descriptions | Deliverables, deadlines, Java 17, one build command, CI |
| Course book, Chapter 4 (Sprint 0) | The steps: vision, boundary, assumptions, backlog, refined story, acceptance examples, DoD |
| Course book, Appendix D.5 (transfer map) | How the book's lending example maps to a theater: item → seat, loan → booking, borrower → patron |
| How a real box office works (our own research) | A clerk at a counter, seats held while a customer decides, a sale, cancellations, broken seats |
| Questions to Dr. Polla (email, 20 Nov) | Asked him to publish the assignment details; team size and scope still open |
| Team kickoff (20 Nov) | Chose the theater domain; work as a pair; Alan leads the code and the window, Amanj leads the requirements, acceptance examples and tests; both review |

## 1.3 Stakeholders

| Stakeholder | What they want from the system |
| --- | --- |
| **Box office clerk** (main user) | See free seats fast, sell without mistakes, answer "who has this seat?" |
| **Theater manager** | No seat ever sold twice; broken seats never sold |
| **Customer (patron)** | Get the seats they asked for; a confirmation |
| **Membership office** | Members get more seats and longer reservations |
| **Outreach office** | Schools and groups can book blocks (later: CR-01) |
| **Finance** | Correct cancellation fees in the daily report |

## 1.4 Vision

> A box office clerk can see which seats are free for a performance, hold them for a
> named customer while the customer decides, and confirm the sale, **without the same
> seat ever being sold twice**.

## 1.5 Scope

| In scope | Out of scope |
| --- | --- |
| Performances with a start and end time | Online booking by the public |
| Seats by row and number, and their state | Payment and refunds |
| Seeing free seats for a performance | Printing tickets |
| Holding seats for a customer, with expiry | Several venues |
| Confirming a hold into a booking | Prices, discounts, seasons |
| Cancelling a booking | Editing the seating plan while running |
| Taking a broken seat out of service | |

## 1.6 Functional requirements (user stories)

| ID | As a… | I want to… | So that… | Priority |
| --- | --- | --- | --- | --- |
| US-01 | clerk | open a performance with its seating plan | I can work on a specific show | Must |
| US-02 | clerk | see which seats are free | I can advise the customer | Must |
| US-03 | clerk | hold seats for a named customer | they can decide without losing them | Must |
| US-04 | clerk | confirm a hold into a booking | the customer owns those seats | Must |
| US-05 | clerk | cancel a booking before the show | the seats go back on sale | Should |
| US-06 | manager | take a seat out of service | a broken seat is never sold | Should |
| US-07 | clerk | check a customer in | a used ticket cannot be cancelled | Could |
| EN-01 | team | have one build command and CI | every change is tested the same way | Must |

Priority uses **MoSCoW**: Must, Should, Could, Won't (this release).

## 1.7 Non-functional requirements

| ID | Requirement | How we will check it |
| --- | --- | --- |
| NFR-1 | A seat is never sold twice | Automated tests for overlapping requests |
| NFR-2 | A new clerk can sell a seat without training | Wireframe walkthrough (Sprint 1) |
| NFR-3 | Every refusal says why, in plain words | Each refusal is a named exception with a message |
| NFR-4 | Builds and tests with one command on any machine | `bash scripts/check.sh` locally and in CI |
| NFR-5 | Rules can be tested without the screen, files or the real clock | Clock and storage passed in from outside |
| NFR-6 | Java 17, Maven, JUnit 5 | Fixed in `pom.xml` |

## 1.8 Constraints vs assumptions

A **constraint** is fixed by someone else. An **assumption** is our guess, so each one
says what changes if it is wrong.

| Constraints | |
| --- | --- |
| K1 | Java 17, Maven, JUnit 5 |
| K2 | One build command; CI runs it |
| K3 | All four milestones due Sun 6 Dec 2026, 00:00 |
| K4 | Team of two; the brief says 3–4 (question sent to Dr. Polla) |

| Assumption | If it is wrong |
| --- | --- |
| A1 One auditorium, fixed seating plan | Seats need a venue |
| A2 A hold lasts 15 minutes | Change one number in the policy |
| A3 A customer may hold at most 6 seats per show | Same: a policy value |
| A4 Money is not modelled | Pricing enters the domain |
| A5 Time windows are half-open: start included, end excluded | One class changes (`TimeWindow`) |
| A6 Clerks are trusted, no logins | Every action needs a user |
| A7 Data lives in memory | Replace the storage adapter only |

## 1.9 Glossary (shared words)

| Word | Meaning | In the code |
| --- | --- | --- |
| Performance | One showing of a play at a date and time | `Performance` |
| Seat | A place, by row and number, for one performance | `Seat`, `SeatId` |
| Patron | The customer | `Patron` |
| Hold | Seats kept for a patron for a short time, not paid | `SeatHold` |
| Booking | A sold ticket | `Booking` |
| Free | In service, not held, not sold, right now | `SeatAvailability` |

## 1.10 The story we refined: US-02 "See free seats"

**INVEST check:** Independent (needs only US-01) · Negotiable (list or seat map is open) ·
Valuable (answers the customer's first question) · Estimable (3 points) · Small (one
query) · Testable (examples below).

**Rule:** a seat is free when it is in service, not in an active booking, and not in a
hold that is still running. Asking changes nothing.

| ID | Given | When | Then | State afterwards |
| --- | --- | --- | --- | --- |
| AQ-01 | Hamlet, nothing held or sold | Clerk asks for free seats | Every seat is listed | Unchanged |
| AQ-02 | Rawa holds C5 | Clerk asks | C5 is not listed | Unchanged |
| AQ-03 | Rawa's hold on C5 ends at 12:15 | Clerk asks at 12:14:59, then 12:15:00 | Not free, then free | The old hold is not deleted |
| AQ-04 | Rawa holds C5 at Hamlet | Clerk asks about C6, and about C5 at Macbeth | Both free | Unchanged |
| AQ-05 | A performance id that does not exist | Clerk asks | An error, not an empty list | Nothing created |

## 1.11 Decisions in Sprint 0

| Decision | Why | Revisit if |
| --- | --- | --- |
| **DN-1** A hold is its own object, not a seat status | A hold runs out by itself; no background job needed to free the seat | Holds must survive a restart |
| **DN-2** Everything in memory, behind storage interfaces | A database costs a sprint and the brief does not ask for it | Data must survive closing the app |
| Start with US-02 | Every other story depends on a correct answer to "what is free?" | — |
| Build the pipeline first (EN-01) | A broken build found in the last week cannot be fixed by working harder | — |

## 1.12 Open questions

| Question | Who answers |
| --- | --- |
| Is a pair OK when the brief says 3–4? | Dr. Polla |
| Can a booking be cancelled right up to the show? | Team decision (became: only before check-in) |
| Does one clerk's hold block another clerk? | Team decision (became: yes, one shared seat map) |

## 1.13 Output of Sprint 0

Vision, scope, backlog, refined US-02 with five acceptance examples, Definition of Done,
team agreement and the build pipeline. Details: `docs/milestone-1/01` to `05`.

**Next (Sprint 1):** sketch the clerk's screens as low-fidelity wireframes, then build
the first vertical slice.
