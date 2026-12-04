# Retrospective, iteration 1

Milestone 2 item 7 asks for a short retrospective with a next action, alongside real
review feedback.

## What went well

The thin slice held. US-02 was small enough to finish and sharp enough to find a real
defect: the expiry boundary was wrong on the first attempt and a test caught it,
rather than a marker catching it. Keeping availability in its own class made AC-5,
the rule that a question changes nothing, almost trivial to assert.

## What did not

The duplication of the half-open rule across two classes was there from the start and
only became visible once the tests were green. Writing the rule in one place first
would have been cheaper than finding it twice.

## What is missing

Real review feedback. Nothing in this iteration has been reviewed by another person,
so item 7 of the Milestone 2 checklist is a gap, not a tick. The same is true of
hosted CI: the workflow exists and has never run.

## Next action

Amanj creates the remote repository and opens a pull request against this baseline,
reviewing the domain and the tests as the author of neither. His comments, and what
changes in response, become the review record. Target: before the next session.
