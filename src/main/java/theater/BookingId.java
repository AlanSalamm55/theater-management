package theater;

import java.util.Objects;

/** Identifies one confirmed booking. */
public record BookingId(String value) {

    public BookingId {
        Objects.requireNonNull(value, "value");
    }

    @Override
    public String toString() {
        return value;
    }
}
