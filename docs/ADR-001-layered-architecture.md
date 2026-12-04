# ADR-001: Four layers with domain-owned ports

**Theater Management System** · SE506 · Team: Alan Salam Mohammed, Amanj Shekhmohamed Khdhir

**Status:** Accepted (Sprint 2). **Deciders:** Alan, Amanj.

## Context

The Sprint 0 code was one package. The legacy registry, notices, storage and a GUI were
all coming, and each would have pulled its own library calls into the rules. We also
needed to test the rules without Swing, files or a real clock.

## Decision

Four packages: `ui → application → domain ← infrastructure`. The interfaces the domain
needs (repositories, patron directory, notification sender, approval register, feature
flags) live in `domain.port`. Infrastructure implements them. `ui.CompositionRoot` is the
only class that may import infrastructure; it builds everything with constructors.

## Options considered

| Option | Why not |
| --- | --- |
| Keep one package | Nothing stops a rule from calling Swing or the file system |
| Classic three layers (ui → service → data) | The domain would depend on the data layer, so storage changes ripple into rules |
| Hexagonal with a module per adapter (Maven multi-module) | Right idea, too heavy for two people and five weeks |

## Consequences

- ✔ Rules are tested with fakes in milliseconds (150 tests, < 2 s).
- ✔ A database or email sender is a new infrastructure class only.
- ✘ More files and one more hop (service → port → adapter) to read.
- The rule is enforced by `scripts/check.sh` and `ArchitectureRulesTest`.

## Revisit if

The team grows past four people (split into Maven modules so the compiler enforces it),
or a second user interface (web) is added.
