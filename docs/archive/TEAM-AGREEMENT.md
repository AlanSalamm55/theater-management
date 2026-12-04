# Team agreement

## How work moves

Board columns: Ready, Building, Review, Done. A card enters Ready when it has
acceptance examples. It is Done when its checks pass in a hosted run on main.
Combined Building plus Review limit: 2. With two people that means neither of us
starts a second card while a review is waiting.

Blocked work stays where it is, marked blocked, and still counts against the limit.

## Branches and review

One short-lived branch per card, named for the card (`us-02-free-seats`). Nothing
reaches main except through a pull request. The other person reviews within one
working day; if that is impossible, say so on the card. A review looks at the claim,
the change and the evidence: does the test actually fail when the rule is broken, and
does the description say what was checked.

## Ownership

Each story has one author and one reviewer, and the roles swap between cards. We do
not both edit the same file on the same day. The final submission asks each of us to
evidence our own contribution, and a repository where every commit is jointly
authored proves nothing about either person.

## Decisions

A choice that changes the domain or the structure gets a decision record before the
code. A disagreement we cannot settle in ten minutes goes to Dr. Polla rather than
into the code as whoever typed first.

## Honesty rules

- Existing capability is never reported as newly delivered.
- A wireframe is never shown as implementation.
- A red CI job is fixed, never silenced.
- No review, meeting or run is recorded that did not happen.
