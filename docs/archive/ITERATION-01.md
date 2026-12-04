# Iteration 1 plan

**Goal.** A clerk can load tonight's performance and get a correct list of free
seats, proved by five checks that run in CI on every push.

US-03 is deliberately not in the goal. If it lands as well, report it as a bonus,
not as a promise made.

> The hours below are placeholders. Replace them with real availability before
> handing anything in.

| | Hours |
| --- | --- |
| Alan, realistic project time this iteration | 6.0 |
| Amanj, realistic project time this iteration | 6.0 |
| Nominal total | 12.0 |
| Less coordination: two 20-minute check-ins and the kickoff meeting | -2.0 |
| Less review: reading and responding to each other's pull requests | -2.0 |
| Less uncertainty: first-time CI setup, toolchain problems | -1.5 |
| **Available for the selected work** | **6.5** |

| Item | Forecast | Who |
| --- | --- | --- |
| EN-01 repository, gate script, hosted workflow | 3.0 | Amanj |
| US-01 load a performance and its seating plan | 1.5 | Alan |
| US-02 free seats, with its five checks | 2.0 | Alan, reviewed by Amanj |
| **Total** | **6.5** | |

The forecast exactly fills the available hours, so there is no slack and the first
surprise pushes something out. The deliberate choice is that the thing pushed out is
US-03, not the CI evidence.

**What would make us replan.** EN-01 passing 4 hours, hosted CI not running by the
midpoint of the iteration, or either of us losing a day. Then US-02's checks are cut
to AC-1, AC-4 and AC-5, with AC-2 and AC-3 recorded as carried, not dropped.
