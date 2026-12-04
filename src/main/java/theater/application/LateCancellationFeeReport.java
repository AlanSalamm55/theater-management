package theater.application;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.List;

// Late cancellation fee report. Written by the previous box office developer.
// Finance runs it every morning. Do not change the output, they paste it into Excel.
public class LateCancellationFeeReport {

    // rows: bookingId, category, price, showDate (yyyy-MM-dd)
    public String run(List<String[]> rows) {
        return run(rows, LocalDate.now());
    }

    // Seam (M4): the same report for a given day, so a test can pin the date.
    String run(List<String[]> rows, LocalDate today) {
        String out = "BOOKING   CATEGORY  PRICE     FEE\n";
        double total = 0;
        for (String[] r : rows) {
            if (r == null || r.length < 4) continue;
            double price = Double.parseDouble(r[2]);
            long days = ChronoUnit.DAYS.between(today, LocalDate.parse(r[3]));
            double fee;
            if (days >= 7) {
                fee = 0;
            } else if (days >= 2) {
                if (r[1].equals("STANDARD")) fee = price * 0.10;
                else if (r[1].equals("MEMBER")) fee = price * 0.05;
                else fee = price * 0.50;
            } else {
                if (r[1].equals("STANDARD")) fee = price * 0.50;
                else if (r[1].equals("MEMBER")) fee = price * 0.25;
                else fee = price * 0.50;
            }
            total = total + fee;
            out = out + String.format("%-10s%-10s%-10.2f%.2f%n", r[0], r[1], price, fee);
        }
        out = out + String.format("TOTAL FEES: %.2f%n", total);
        return out;
    }
}
