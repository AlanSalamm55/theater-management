# Definition of Done

Applies to every story and enabler, in this and every later iteration.

A card is Done when all of these hold:

- [ ] Every acceptance example for the card is automated, and each check has been seen to fail when its rule is broken
- [ ] The gate command passes from a fresh checkout on another machine
- [ ] A hosted CI run on main passed for the merge commit, and the run is linked from the card
- [ ] The other person reviewed the pull request and their comments are resolved, not just read
- [ ] Any design choice the card forced has a decision record, written before the merge
- [ ] The README still tells the truth about how to run the thing
- [ ] No commented-out code, and no TODO without a backlog ID next to it

## Ready policy

A card may enter Building when it has an actor, a value, acceptance examples with
state effects, and no unresolved policy question that changes its behaviour.

## How this differs from acceptance criteria

Acceptance criteria describe what the software must do for one story, and differ for
every card. The Definition of Done describes the standard the work must reach before
anyone calls it finished, and is identical for every card. A story can satisfy every
acceptance criterion and still not be Done: that is the case where the behaviour
works on one laptop and has never run in CI.

## Not covered

Performance, accessibility and security. Nothing in Milestone 1 selects for them. If
a later story does, this document grows a line.
