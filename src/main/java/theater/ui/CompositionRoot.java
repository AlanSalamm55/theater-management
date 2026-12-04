package theater.ui;

import java.nio.file.Path;
import java.time.Clock;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;
import theater.application.BoxOfficeService;
import theater.application.CustomerDesk;
import theater.application.GroupBookingGate;
import theater.domain.GroupPolicy;
import theater.domain.PatronCategory;
import theater.domain.PatronId;
import theater.domain.PatronPolicy;
import theater.domain.SeatLimitPolicy;
import theater.domain.port.FeatureFlags;
import theater.infrastructure.AuditingNotificationSender;
import theater.infrastructure.CsvApprovalRegister;
import theater.infrastructure.FirstMatchPatronDirectory;
import theater.infrastructure.InMemoryBookingRepository;
import theater.infrastructure.InMemoryCounterPatrons;
import theater.infrastructure.InMemoryHoldRepository;
import theater.infrastructure.InMemoryPerformanceRepository;
import theater.infrastructure.LegacyPatronRegistryAdapter;
import theater.infrastructure.LogNotificationSender;
import theater.infrastructure.PropertiesFeatureFlags;
import theater.infrastructure.SyntheticPatronRegistry;

/**
 * The one place that chooses concrete classes and wires them together by constructor
 * injection. It is the only class outside infrastructure allowed to import infrastructure
 * (the documented exception in the dependency matrix, like the book's bootstrap).
 */
final class CompositionRoot {

    private final BoxOfficeService service;
    private final DemoSwitches switches;
    private final List<PatronId> customers;
    private final CustomerDesk desk;

    CompositionRoot(Clock clock, Path approvalFile, Consumer<String> log) {
        PropertiesFeatureFlags flags = PropertiesFeatureFlags.allOff();          // CR-01 default OFF
        SyntheticPatronRegistry registry = SyntheticPatronRegistry.sample();
        InMemoryCounterPatrons counterPatrons = new InMemoryCounterPatrons();
        desk = new CustomerDesk(counterPatrons);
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
                new FirstMatchPatronDirectory(counterPatrons, new LegacyPatronRegistryAdapter(registry)),
                policies,
                new GroupBookingGate(flags, new CsvApprovalRegister(approvalFile), clock),
                new AuditingNotificationSender(delivery, log));

        switches = new DemoSwitches(
                on -> flags.set(FeatureFlags.GROUP_BOOKING, on),
                delivery::setFailing,
                down -> {
                    if (down) {
                        registry.switchOff();
                    } else {
                        registry.switchOn();
                    }
                });
        customers = registry.codes().stream().map(PatronId::of).toList();
        SampleData.openSamplePerformances(service);
    }

    BoxOfficeService service() {
        return service;
    }

    DemoSwitches switches() {
        return switches;
    }

    /** The demo registry's card numbers, so the clerk can pick a customer from a list. */
    List<PatronId> customers() {
        return customers;
    }

    CustomerDesk desk() {
        return desk;
    }
}
