package theater.support;

import java.time.Instant;
import java.util.Map;
import theater.application.BoxOfficeService;
import theater.application.CustomerDesk;
import theater.application.GroupBookingGate;
import theater.domain.GroupPolicy;
import theater.domain.PatronCategory;
import theater.domain.Performance;
import theater.domain.PerformanceId;
import theater.domain.SeatId;
import theater.domain.SeatLimitPolicy;
import theater.domain.port.NotificationSender;
import theater.infrastructure.FirstMatchPatronDirectory;
import theater.infrastructure.InMemoryBookingRepository;
import theater.infrastructure.InMemoryCounterPatrons;
import theater.infrastructure.InMemoryHoldRepository;
import theater.infrastructure.InMemoryPerformanceRepository;
import theater.infrastructure.LegacyPatronRegistryAdapter;
import theater.infrastructure.PropertiesFeatureFlags;
import theater.infrastructure.SyntheticPatronRegistry;

/**
 * The test composition root: real domain and application objects, fakes for storage
 * and the registry, a stub clock, and a spy (or any sender) for notices.
 */
public final class Fixture {

    public static final Instant NOON = Instant.parse("2026-12-05T12:00:00Z");
    public static final PerformanceId HAMLET = PerformanceId.of("HAMLET-1218");
    public static final PerformanceId MACBETH = PerformanceId.of("MACBETH-1219");

    public final MutableClock clock = new MutableClock(NOON);
    public final SyntheticPatronRegistry registry = SyntheticPatronRegistry.sample();
    public final PropertiesFeatureFlags flags = PropertiesFeatureFlags.allOff();
    public final CountingApprovalRegister approvals = new CountingApprovalRegister();
    public final SpyNotificationSender spy = new SpyNotificationSender();
    public final InMemoryCounterPatrons counterPatrons = new InMemoryCounterPatrons();
    public final CustomerDesk desk = new CustomerDesk(counterPatrons);
    public final BoxOfficeService service;

    public Fixture() {
        this(null);
    }

    /** Pass a sender to replace the spy, for example a fault double. */
    public Fixture(NotificationSender sender) {
        service = new BoxOfficeService(clock,
                new InMemoryPerformanceRepository(), new InMemoryHoldRepository(), new InMemoryBookingRepository(),
                new FirstMatchPatronDirectory(counterPatrons, new LegacyPatronRegistryAdapter(registry)),
                Map.of(PatronCategory.STANDARD, SeatLimitPolicy.standard(),
                        PatronCategory.MEMBER, SeatLimitPolicy.member(),
                        PatronCategory.GROUP, new GroupPolicy()),
                new GroupBookingGate(flags, approvals, clock),
                sender == null ? spy : sender);
        service.openPerformance(new Performance(HAMLET, "Hamlet",
                Instant.parse("2026-12-18T16:00:00Z"), Instant.parse("2026-12-18T18:30:00Z"),
                SeatId.plan(new String[] {"A", "B", "C", "D", "E"}, 10)));
        service.openPerformance(new Performance(MACBETH, "Macbeth",
                Instant.parse("2026-12-19T16:00:00Z"), Instant.parse("2026-12-19T18:00:00Z"),
                SeatId.plan(new String[] {"A", "B", "C", "D", "E"}, 10)));
    }

    public static SeatId seat(String id) {
        return SeatId.of(id.substring(0, 1), Integer.parseInt(id.substring(1)));
    }
}
