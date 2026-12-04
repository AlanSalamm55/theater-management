# 2. Low-Fidelity Wireframes

**Theater Management System** · SE506 · Team: Alan Salam Mohammed, Amanj Shekhmohamed Khdhir<br>
**Sprint 1** · 28 November – 3 December 2026

---

## 2.1 Goal

Before building screens, sketch **what the clerk sees and in what order**, so we agree on
the flow while changes are still cheap. Input: the user stories and acceptance examples
from *1. Requirements Gathering*.

## 2.2 Why low fidelity

| Rule we followed | Why |
| --- | --- |
| Greyscale boxes and labels only, no colours or styling | Feedback stays on the **flow**, not on looks |
| Real words on every button ("Sell to customer", not "Button 1") | Tests whether a clerk understands the screen without training (NFR-2) |
| Show every state: free, picked, reserved, sold, broken | A seat's state is the main thing the clerk reads |
| Draw the error cases too | Every refusal must say why (NFR-3) |
| One sketch per task, not per pixel | Quick to throw away and redraw |

## 2.3 The clerk's task

![Task flow](img/wf-3-task-flow.svg)

*A customer arrives → pick the show → pick (or add) the customer → click the seats →
Sell, or Reserve if they pay later → the ticket appears in the list. If something is not
allowed, a message says why and the clerk fixes it.*

## 2.4 Wireframe W1: the counter screen

![Counter screen](img/wf-1-counter-screen.svg)

| # | Area | What it is for | Stories |
| --- | --- | --- | --- |
| 1 | Show | Pick the performance by title and time, never by an id | US-01 |
| 2 | Customer | Pick by name; **Add patron** (member, group) or **Walk-in** (no card) | US-03, US-09, US-10 |
| 3 | Seat map | Seats by row and number, facing the stage; click free seats to pick them | US-02, US-03 |
| 4 | Actions | **Sell to customer** (main action), Reserve, Clear, Mark broken | US-03, US-04, US-06 |
| 5 | Seat details | Click a taken seat: who has it, paid or not, ticket ref | US-02 |
| 6 | Reserved / Sold tickets | Turn a reservation into a sale; check in, finish or cancel a ticket | US-04, US-05, US-07 |
| 7 | What happened | Every action and refusal in plain words | NFR-3 |

## 2.5 Wireframe W2: dialogs and refusals

![Dialogs and refusals](img/wf-2-dialogs-and-refusals.svg)

- **Add patron:** name and type; the dialog shows what that type may do before saving.
- **Walk-in:** one click, name optional, always a standard customer with their own card.
- **Not possible:** every refusal names the reason (seat taken, limit reached, not approved).
- **Check the name:** a bad name keeps the dialog open so the clerk can fix it.

## 2.6 Decisions the wireframes settled

| Decision | Why |
| --- | --- |
| The screen follows the clerk's steps, left to right, top to bottom | The order the customer asks things in |
| **Sell** in one click; **Reserve** is the second option | Most customers pay at the counter |
| Show names first; card numbers and refs small | Two customers can share a name, so the card stays, but nobody should have to read ids |
| Clicking a taken seat answers "who has it?" | The clerk's most common question after "what is free?" |
| Walk-ins get their own card each | A shared walk-in account would make all strangers share one seat limit |
| Refusals are messages, never silent failures | The clerk must be able to explain it to the customer |

## 2.7 Walkthrough

**Check against the requirements:** each acceptance example AQ-01 to AQ-05 can be
performed and seen on W1 (for AQ-03, the reserved seat turns free when the time runs out).

**Walkthrough with a "clerk":** Amanj played the clerk on the paper wireframes while Alan
played a customer. Two things were confusing: the screen showed card numbers and refs
where a clerk looks for names, and selling took two steps (hold, then confirm) for a
customer paying on the spot. Both changed: names first, and a one-click **Sell**.

## 2.8 What happens next

W1 and W2 become the Swing window in the vertical slice (*3. Vertical Slice*). Colours
are added only there: green free, blue picked, amber reserved, red sold, grey broken.
