package theater.application;

import static org.junit.jupiter.api.Assertions.assertEquals;

import java.time.LocalDate;
import java.util.Arrays;
import java.util.List;
import java.util.Locale;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

/**
 * Characterisation tests: they record what the legacy report DOES today, right or wrong,
 * so the refactoring can prove it changed nothing. A test name ending in "_SD01" pins
 * suspected defect SD-01 (see docs/milestone-4/01). It is kept, not fixed, until the
 * product owner decides.
 */
class LateCancellationFeeReportCharacterisationTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 12, 5);
    private final LateCancellationFeeReport report = new LateCancellationFeeReport();
    private Locale saved;

    @BeforeEach
    void pinLocale() {
        saved = Locale.getDefault();
        Locale.setDefault(Locale.ROOT);          // String.format follows the machine's locale
    }

    @AfterEach
    void restoreLocale() {
        Locale.setDefault(saved);
    }

    private List<String> linesFor(String[]... rows) {
        return Arrays.asList(report.run(Arrays.asList(rows), TODAY).split("\\R"));
    }

    private static String[] row(String id, String category, String price, int daysAhead) {
        return new String[] {id, category, price, TODAY.plusDays(daysAhead).toString()};
    }

    @Test
    void c1_anEmptyListPrintsTheHeaderAndAZeroTotal() {
        assertEquals(List.of("BOOKING   CATEGORY  PRICE     FEE", "TOTAL FEES: 0.00"), linesFor());
    }

    @Test
    void c2_sevenOrMoreDaysAheadIsFree() {
        assertEquals("B1        STANDARD  20.00     0.00", linesFor(row("B1", "STANDARD", "20", 7)).get(1));
    }

    @Test
    void c3_twoToSixDaysAheadCostsTenPercentForStandardAndFiveForMembers() {
        List<String> lines = linesFor(row("B1", "STANDARD", "20", 6), row("B2", "MEMBER", "20", 2));

        assertEquals("B1        STANDARD  20.00     2.00", lines.get(1));
        assertEquals("B2        MEMBER    20.00     1.00", lines.get(2));
    }

    @Test
    void c4_underTwoDaysCostsHalfForStandardAndAQuarterForMembers() {
        List<String> lines = linesFor(row("B1", "STANDARD", "20", 1), row("B2", "MEMBER", "20", 0));

        assertEquals("B1        STANDARD  20.00     10.00", lines.get(1));
        assertEquals("B2        MEMBER    20.00     5.00", lines.get(2));
    }

    @Test
    void c5_aShowInThePastIsTreatedAsUnderTwoDays() {
        assertEquals("B1        STANDARD  20.00     10.00", linesFor(row("B1", "STANDARD", "20", -3)).get(1));
    }

    @Test
    void c6_anyOtherCategoryPaysHalfEvenWithAWeekLess_SD01() {
        assertEquals("G1        GROUP     400.00    200.00", linesFor(row("G1", "GROUP", "400", 3)).get(1));
    }

    @Test
    void c7_shortAndNullRowsAreSkippedSilently() {
        List<String> lines = linesFor(new String[] {"B1", "STANDARD"}, null, row("B2", "MEMBER", "10", 30));

        assertEquals(List.of("BOOKING   CATEGORY  PRICE     FEE", "B2        MEMBER    10.00     0.00",
                "TOTAL FEES: 0.00"), lines);
    }

    @Test
    void c8_theTotalAddsEveryFee() {
        List<String> lines = linesFor(row("B1", "STANDARD", "20", 1), row("B2", "MEMBER", "20", 3),
                row("B3", "STANDARD", "15.50", 10));

        assertEquals("TOTAL FEES: 11.00", lines.get(lines.size() - 1));
    }

    @Test
    void c9_moneyIsRoundedOnlyWhenPrinted() {
        List<String> lines = linesFor(row("B1", "MEMBER", "0.10", 3), row("B2", "MEMBER", "0.10", 3),
                row("B3", "MEMBER", "0.10", 3));

        assertEquals("B1        MEMBER    0.10      0.01", lines.get(1));   // 0.005 shown as 0.01
        assertEquals("TOTAL FEES: 0.02", lines.get(4));                     // 0.015 in double
    }
}
