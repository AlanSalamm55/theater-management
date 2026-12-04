# 2. Interfaces and dependency inversion

**Theater Management System** · SE506 · Team: Alan Salam Mohammed, Amanj Shekhmohamed Khdhir

## Narrow ports, owned by the domain

All in `theater.domain.port`. Each one says only what the box office needs.

| Port | Methods | Real adapter | Test double |
| --- | --- | --- | --- |
| `NotificationSender` | `send(Notice)` | `LogNotificationSender` wrapped in `AuditingNotificationSender` | `SpyNotificationSender`, fault lambda |
| `java.time.Clock` (JDK) | `instant()` | `Clock.system(...)` | `MutableClock` (stub) |
| `HoldRepository` | `save`, `find`, `remove`, `all` | `InMemoryHoldRepository` | the same in-memory class (fake) |
| `BookingRepository`, `PerformanceRepository` | `save`, `find`, `all` | in-memory | in-memory (fake) |
| `PatronDirectory` | `find(PatronId)` | `FirstMatchPatronDirectory` (counter patrons, then `LegacyPatronRegistryAdapter`) | `SyntheticPatronRegistry` behind the real adapter |
| `PatronRegister` | `register(name, category)`, `registerWalkIn(name)` | `InMemoryCounterPatrons` | the same |
| `ApprovalRegister` | `find(patron, performance)` | `CsvApprovalRegister` | `CountingApprovalRegister` (fake + counter) |
| `FeatureFlags` | `isEnabled(name)` | `PropertiesFeatureFlags` | the same |

**Why not one fat interface?** The first idea was a `BoxOfficeGateway` with `send`,
`now`, `saveHold`, `findPatron`, ... Every test would have to stub ten methods to use
one, and a change to notices would recompile storage code. With narrow ports a
`HoldRepository` user cannot even see `send`. (ISP)

**DIP:** the service depends on `domain.port` interfaces. The infrastructure classes
implement them. Arrows point *into* the domain; the domain imports nothing from
`infrastructure` (checked by `ArchitectureRulesTest` and `scripts/check.sh`).

## Notification failure policy

1. Store the booking **first**, then send. The seat sale is the important part.
2. **One attempt.** No hidden retry: a retry can send the notice twice.
3. If `send` throws the declared `NotificationException`, keep the booking and return
   `ConfirmationResult(noticeDelivered = false)`. The window shows *"booking kept; the
   confirmation notice could not be sent"*, so the clerk can tell the patron.
4. Any other exception is a bug. It is **not** caught.

Tests: `NotificationPolicyTest` (all four rules). Try it in the window: tick
"Notices fail", then confirm a hold.

## Composition root

The only class that knows the concrete classes: `ui.CompositionRoot`.

```java
PropertiesFeatureFlags flags = PropertiesFeatureFlags.allOff();          // CR-01 default OFF
SyntheticPatronRegistry registry = SyntheticPatronRegistry.sample();
LogNotificationSender delivery = new LogNotificationSender(log);

Map<PatronCategory, PatronPolicy> policies = Map.of(
        PatronCategory.STANDARD, SeatLimitPolicy.standard(),
        PatronCategory.MEMBER, SeatLimitPolicy.member(),
        PatronCategory.GROUP, new GroupPolicy());

service = new BoxOfficeService(
        clock,
        new InMemoryPerformanceRepository(),
        new InMemoryHoldRepository(),
        new InMemoryBookingRepository(),
        new LegacyPatronRegistryAdapter(registry),
        policies,
        new GroupBookingGate(flags, new CsvApprovalRegister(approvalFile), clock),
        new AuditingNotificationSender(delivery, log));
```

Tests have their own root, `support.Fixture`, that swaps in the stub clock and the spy.
Constructor injection everywhere: no `new` of a collaborator inside a rule class, no
static `now()`.
