# 3. Layered package architecture

**Theater Management System** · SE506 · Team: Alan Salam Mohammed, Amanj Shekhmohamed Khdhir

## Packages

```mermaid
flowchart TD
    ui["theater.ui<br/>Swing window, console demo, CompositionRoot"]
    app["theater.application<br/>BoxOfficeService, GroupBookingGate"]
    dom["theater.domain<br/>entities, values, policies, rules"]
    port["theater.domain.port<br/>repository, directory, sender, register, flags"]
    infra["theater.infrastructure<br/>in-memory storage, adapters, CSV, decorator"]
    ui --> app
    ui --> dom
    app --> dom
    app --> port
    infra --> port
    infra --> dom
    ui -. "CompositionRoot only" .-> infra
```

## Dependency matrix (row may import column)

| from \ to | ui | application | domain (+port) | infrastructure |
| --- | --- | --- | --- | --- |
| **ui** | ✔ | ✔ | ✔ | only `CompositionRoot` |
| **application** | ✘ | ✔ | ✔ | ✘ |
| **domain** | ✘ | ✘ | ✔ | ✘ |
| **infrastructure** | ✘ | ✘ | ✔ | ✔ |

## Checked by a script, twice

1. `scripts/check.sh` step 1 greps every forbidden import and stops the gate.
2. `ArchitectureRulesTest` reads every source file inside the test suite, so running
   `mvn test` alone cannot skip the rule.

Try it: add `import theater.infrastructure.InMemoryHoldRepository;` to any domain class
and run the gate. It fails with the file name.

## Package principles

| Principle | How it shows here |
| --- | --- |
| **REP** (reuse = release) | The domain could ship as its own jar: it has no outside dependency |
| **CCP** (change together) | All CR-01 parts that change together sit together: `GroupPolicy` in domain, `GroupBookingGate` in application |
| **CRP** (don't force unused deps) | Ports are split, so the CSV register's users don't see storage |
| **ADP** (no cycles) | Arrows only point down or into the domain; the matrix has no pair of ✔ both ways |
| **SDP** (depend on stable) | Everything depends on the domain; the domain depends on nothing |
| **SAP** (stable = abstract) | The most depended-on package, `domain.port`, is all interfaces and records |

## Entities vs value objects

| Entity (identity, changes over time) | Value object (equal by value, immutable) |
| --- | --- |
| `Performance` (by `PerformanceId`) | `TimeWindow` |
| `Seat` (can go out of service) | `SeatId`, `PerformanceId`, `PatronId`, `HoldId`, `BookingId` |
| `SeatHold` | `Patron`, `Notice`, `GroupApproval` |
| `Booking` (moves through states) | `SeatLimitPolicy` |

## Repository owned by the domain

`HoldRepository` is declared in `theater.domain.port` and implemented in
`theater.infrastructure`. The domain says *what it needs* ("save a hold, find it,
list them"); the infrastructure decides *how*. A database adapter would be a new class
in infrastructure. Nothing in domain or application would change. See ADR-001.
