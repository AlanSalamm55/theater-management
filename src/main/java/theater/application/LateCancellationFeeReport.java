package theater.application;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

/**
 * Late cancellation fee report. Finance runs it every morning and pastes the output into
 * Excel, so the text must not change.
 *
 * Refactored in small steps under the characterisation tests (docs/milestone-4/01):
 * extract the fee rule, name the bands, build the text with a StringBuilder. Money is
 * still double and the 50% fallback (SD-01) is still there on purpose: changing either
 * changes the output, and that is a product decision, not a refactoring.
 */
public class LateCancellationFeeReport {

    private static final String HEADER = "BOOKING   CATEGORY  PRICE     FEE\n";
    private static final long FREE_FROM_DAYS = 7;
    private static final long REDUCED_FROM_DAYS = 2;

    /** rows: bookingId, category, price, showDate (yyyy-MM-dd). Short or null rows are skipped. */
    public String run(List<String[]> rows) {
        return run(rows, LocalDate.now());
    }

    /** Seam: the same report for a given day, so a test can pin the date. */
    String run(List<String[]> rows, LocalDate today) {
        StringBuilder out = new StringBuilder(HEADER);
        double total = 0;
        for (String[] row : rows) {
            if (row == null || row.length < 4) {
                continue;
            }
            String category = row[1];
            double price = Double.parseDouble(row[2]);
            long daysAhead = ChronoUnit.DAYS.between(today, LocalDate.parse(row[3]));
            double fee = price * feeRate(category, daysAhead);
            total += fee;
            out.append(String.format("%-10s%-10s%-10.2f%.2f%n", row[0], category, price, fee));
        }
        out.append(String.format("TOTAL FEES: %.2f%n", total));
        return out.toString();
    }

    /** The share of the price kept when a booking is cancelled this many days before the show. */
    static double feeRate(String category, long daysAhead) {
        if (daysAhead >= FREE_FROM_DAYS) {
            return 0;
        }
        boolean reducedBand = daysAhead >= REDUCED_FROM_DAYS;
        return switch (category) {
            case "STANDARD" -> reducedBand ? 0.10 : 0.50;
            case "MEMBER" -> reducedBand ? 0.05 : 0.25;
            default -> 0.50;                                  // SD-01: kept as found
        };
    }
}
