package theater;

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

    @Override
    public String toString() {
        return row + number;
    }
}
