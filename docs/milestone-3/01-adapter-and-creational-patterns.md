# 1. Adapter, and the other patterns we considered (Sprint 2)

**Theater Management System** · SE506 · Team: Alan Salam Mohammed, Amanj Shekhmohamed Khdhir

## Adapter: the legacy patron registry

The theater already has an old patron registry. It answers a code with a row of
one-letter codes: tier `S`/`M`/`G`, status `A` (active) or `X` (lapsed). We cannot change
it. The box office wants a `PatronDirectory` that returns our own `Patron`.

**Object Adapter**: `LegacyPatronRegistryAdapter` *implements* `PatronDirectory` and *holds*
a `LegacyPatronRegistry`. (A class adapter would extend the legacy class; Java has single
inheritance and we do not want legacy methods leaking into our type.)

```mermaid
classDiagram
    class PatronDirectory {
        <<interface>>
        +find(PatronId) Optional~Patron~
    }
    class LegacyPatronRegistryAdapter {
        -LegacyPatronRegistry registry
        +find(PatronId) Optional~Patron~
    }
    class LegacyPatronRegistry {
        <<legacy>>
        +lookup(String code) Row
    }
    class BoxOfficeService
    BoxOfficeService --> PatronDirectory
    PatronDirectory <|.. LegacyPatronRegistryAdapter
    LegacyPatronRegistryAdapter --> LegacyPatronRegistry
```

## Translation and failure table

| Legacy answer | Our answer | Test |
| --- | --- | --- |
| Row, tier `S`, status `A` | `Patron(STANDARD)` | `validTierCodesBecomeOurCategories` |
| Row, tier `M`, status `A` | `Patron(MEMBER)` | same |
| Row, tier `G`, status `A` | `Patron(GROUP)` | same |
| `null` (unknown code) | `Optional.empty()` | `anUnknownCodeIsAnEmptyAnswer` |
| Row, status `X` (lapsed) | `Optional.empty()` | `aLapsedPatronIsAnEmptyAnswer` |
| Row, tier `Q` (corrupted) | `DirectoryException` | `anUnknownTierIsAFailureNotAGuess` |
| Row, status `?` (corrupted) | `DirectoryException` | `anUnknownStatusIsAFailure` |
| Row for a different code | `DirectoryException` | `aRowForSomeoneElseIsAFailure` |
| `RegistryFailure` (outage) | `DirectoryException` with the cause kept | `anOutageIsAFailureThatKeepsTheCause` |
| Any other exception | passes through unchanged | `anUnexpectedExceptionPassesStraightThrough` |

**Absence is not failure.** "No such patron" is an answer (empty). "Cannot ask" is a
failure (exception). Mixing them up would tell a clerk a member does not exist when
the registry is just down. Try it: tick "Registry down" in the window.

## One extra pattern: Decorator

`AuditingNotificationSender` *is* a `NotificationSender` and *holds* one. It writes
`audit: attempt`, delegates, then writes `audit: sent` or `audit: failed` and rethrows.
The service does not know it is there. Order is tested in
`AuditingNotificationSenderTest`. Adding retry later would be another decorator; the
order (audit outside retry or inside) changes what the audit shows, so it would need
its own test.

## One pattern we declined: Abstract Factory

We considered a `BoxOfficeFactory` with `createRepositories()`, `createSender()` for
"demo" and "test" families. Rejected: there is one composition root for the app and
one (`Fixture`) for tests, each about 40 lines. A factory hierarchy would add two
interfaces and four classes to hide two constructors. *Revisit if* we get a real
second family, e.g. database storage plus email notices.
