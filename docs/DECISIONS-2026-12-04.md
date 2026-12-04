# Decisions made on 4 Dec 2026

Short list of what we decided today and why, so either of us can explain it.
Bigger ones also have an ADR. "Where" points to the code or doc.

## Project and process

| # | Decision | Why | Where |
| --- | --- | --- | --- |
| 1 | Keep the Theater domain and do all four milestones today | Domain already approved; everything is due Sun 6 Dec 00:00 | `docs/milestone-1..4` |
| 2 | Alan writes the book review himself; Claude gives an outline and checklist only | The brief bans AI summaries and wants page numbers from our own reading | `../book-review-outline.md` |
| 3 | Hours and board dates not logged at the time are estimated afterwards and labelled as estimates | The tables must be complete, and a reader must know which numbers were measured | all milestone docs |
| 4 | Archive the 27 Nov drafts instead of deleting them | Keeps the history visible | `docs/archive/` |
| 5 | Private GitHub repo `AlanSalamm55/theater-management` | Add Amanj and Dr. Polla as collaborators when needed | GitHub |

## Design

| # | Decision | Why | Where |
| --- | --- | --- | --- |
| 6 | Four layers, interfaces (ports) owned by the domain; only `CompositionRoot` sees infrastructure | Rules testable without Swing, files or a real clock | ADR-001, `ArchitectureRulesTest` |
| 7 | No IoC container, no Abstract Factory | One 40-line composition root is easier to read | Milestone 3 §1 |
| 8 | `SeatLimitPolicy` is one record with `standard()` / `member()`, not a class each | They differ only in two numbers | `SeatLimitPolicy` |
| 9 | CR-01: `GroupPolicy` stays a pure rule; the approval check is a separate `GroupBookingGate` | Reading a file inside a policy would break its contract (LSP) | ADR-002 |
| 10 | Group booking flag **off by default**, checked first; a broken approval file **refuses** the sale | Ship the code dark; never sell 40 seats on a broken file | ADR-002 |
| 11 | Confirmation notice: store the booking first, one attempt, keep the booking if the notice fails | The sale matters more than the message; a retry could send it twice | Milestone 2 §2 |
| 12 | Legacy registry adapter: "not found" is empty, "cannot ask" is an error, unknown codes are errors | Never tell a clerk a member does not exist when the registry is just down | Milestone 3 §1 |
| 13 | Seat limit compares `asked <= max - held` | `held + asked` overflowed (found by a test) | `SeatLimitPolicy` |
| 14 | Legacy fee report: keep SD-01 (groups pay 50%) and `double` money for now | Changing them changes Finance's numbers; that is a product decision | Milestone 4 §1 |
| 15 | Test the approval CSV with real files, not mocks | The bugs live in the file format | `CsvApprovalRegisterTest` |

## The counter screen

| # | Decision | Why | Where |
| --- | --- | --- | --- |
| 16 | Screen follows the clerk's steps: show → customer → seats → Sell; no step numbers | The "4." on Sell looked like a seat count | `BoxOfficeFrame` |
| 17 | One-click **Sell** (hold + confirm); **Reserve** kept for pay-later | Most customers pay on the spot | `BoxOfficeService.sell` |
| 18 | Hover or click a taken seat to see who has it | "Who has this seat?" is the clerk's first question | `bookingOn`, `liveHoldOn` |
| 19 | Show names first; card numbers and refs stay but small | Two people can share a name, so the system keys on the card | README "Card numbers" |
| 20 | Card letters: **P** registry, **C** added at the counter, **W** walk-in; **H** reservation, **B** ticket | Lists never clash, and you can tell where a customer came from | `InMemoryCounterPatrons` |
| 21 | Registry patrons are read-only; counter patrons are kept in our own list, looked up first | We cannot write to the old registry; counter patrons still work if it is down | `FirstMatchPatronDirectory` |
| 22 | **Add patron** picks a type (Standard / Member / Group), not a custom seat number per person | One place decides what a type may do | `CustomerDesk.addPatron` |
| 23 | A new Group still needs the flag on and an outreach approval | Same CR-01 rule for everyone | `AddPatronTest` |
| 24 | **Walk-in**: one click, name optional, always standard, own W card each | A shared walk-in account would make all strangers share one 6-seat limit | `CustomerDesk.addWalkIn` |
| 25 | Name rule in the domain: letters of any alphabet, digits after the first letter, `' - .`, 2–50 chars; no symbols | Stops junk like `@@@` while allowing Kurdish, Arabic and names like O'Brien | `PatronName`, `PatronNameTest` |

## Still open

| Question | Owner |
| --- | --- |
| Is a pair OK when the brief says teams of 3–4? | Alan, ask Dr. Polla |
| What should a group pay when cancelling 2–6 days before (SD-01)? | Ask Finance / product owner |
| Link a walk-in's W tickets if they later become a member (P card)? | Not needed for the assignment; known limit |
| Hours and board dates | Reconstructed estimates, labelled as such in every table |
| PR reviews on GitHub | Next step: Alan opens, Amanj reviews |
