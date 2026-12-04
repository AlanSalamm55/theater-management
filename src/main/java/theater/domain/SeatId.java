package theater.domain;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/** Where a seat is: a row letter and a number within that row. A value, not an entity. */
public record SeatId(String row, int number) {

    public SeatId {
        Objects.requireNonNull(row, "row");
        if (row.isBlank()) {
            throw new IllegalArgumentException("row must not be blank");
        }
        if (number < 1) {
            throw new IllegalArgumentException("seat number must be 1 or more, was " + number);
        }
    }

    public static SeatId of(String row, int number) {
        return new SeatId(row, number);
    }

    /** A rectangular seating plan: rows A.. with the same number of seats in each. */
    public static List<SeatId> plan(String[] rows, int seatsPerRow) {
        List<SeatId> plan = new ArrayList<>();
        for (String row : rows) {
            for (int number = 1; number <= seatsPerRow; number++) {
                plan.add(of(row, number));
            }
        }
        return List.copyOf(plan);
    }

    @Override
    public String toString() {
        return row + number;
    }
}
