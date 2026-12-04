package theater.ui;

import java.time.OffsetDateTime;
import theater.application.BoxOfficeService;
import theater.domain.Performance;
import theater.domain.PerformanceId;
import theater.domain.SeatId;

/** Synthetic performances for the GUI and the demo. No real data anywhere in the project. */
final class SampleData {

    private SampleData() {
    }

    static void openSamplePerformances(BoxOfficeService service) {
        String[] rows = {"A", "B", "C", "D", "E", "F"};
        service.openPerformance(new Performance(PerformanceId.of("HAMLET-1218"), "Hamlet",
                OffsetDateTime.parse("2026-12-18T19:00:00+03:00").toInstant(),
                OffsetDateTime.parse("2026-12-18T21:30:00+03:00").toInstant(),
                SeatId.plan(rows, 10)));
        service.openPerformance(new Performance(PerformanceId.of("MACBETH-1219"), "Macbeth",
                OffsetDateTime.parse("2026-12-19T19:00:00+03:00").toInstant(),
                OffsetDateTime.parse("2026-12-19T21:00:00+03:00").toInstant(),
                SeatId.plan(rows, 10)));
    }
}
